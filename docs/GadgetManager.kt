package eu.depau.etchdroid.gadget

import android.os.Environment
import java.io.File

/**
 * Turns the phone itself into a USB Mass Storage device using the kernel ConfigFS
 * USB gadget interface. The host PC sees a real block device (not MTP), so it can
 * boot from a mounted .iso/.img. Requires root (KernelSU/Magisk/APatch) and a
 * kernel built with USB gadget mass_storage + configfs support.
 */
object GadgetManager {

    data class CommandResult(val exitCode: Int, val out: String, val err: String) {
        val ok: Boolean get() = exitCode == 0
    }

    private val gadgetDir = "/sys/kernel/config/usb_gadget/g1"

    private fun runRoot(cmd: String): CommandResult = try {
        val process = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
        val out = process.inputStream.bufferedReader().use { it.readText() }
        val err = process.errorStream.bufferedReader().use { it.readText() }
        val code = process.waitFor()
        CommandResult(code, out, err)
    } catch (e: Exception) {
        CommandResult(-1, "", e.message ?: "unknown error")
    }

    /** Whether we can obtain a root shell. */
    fun isRootAvailable(): Boolean {
        val r = runRoot("id -u")
        return r.ok && r.out.trim() == "0"
    }

    /** First available USB Device Controller, e.g. "fe80xxxx.usb" or "mt65xx". */
    fun getUdc(): String? {
        val r = runRoot("ls /sys/class/udc 2>/dev/null | head -n 1")
        val value = r.out.trim().lines().firstOrNull()?.trim()
        return if (!value.isNullOrEmpty()) value else null
    }

    /** Currently bound UDC (empty string means not mounted). */
    fun currentUdc(): String {
        val r = runRoot("cat $gadgetDir/UDC 2>/dev/null")
        return r.out.trim()
    }

    /** Whether configfs usb_gadget is usable on this device. */
    fun configfsSupported(): Boolean {
        val r = runRoot("ls -d /sys/kernel/config/usb_gadget 2>/dev/null")
        return r.ok && r.out.contains("usb_gadget")
    }

    /** Whether the kernel exports the mass_storage gadget function. */
    fun massStorageSupported(): Boolean {
        val r = runRoot("ls -d /sys/kernel/config/usb_gadget/*/functions/mass_storage* 2>/dev/null; " +
                "ls /sys/kernel/config/usb_gadget/g1/functions 2>/dev/null | grep -i mass_storage")
        return r.out.contains("mass_storage")
    }

    data class ImageFile(val path: String, val name: String, val sizeMb: Long)

    /** Scan common external-storage directories for.raw/.iso/.img/.bin images. */
    fun listImages(): List<ImageFile> {
        val roots = listOfNotNull(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            File(Environment.getExternalStorageDirectory(), "Download"),
            Environment.getExternalStorageDirectory(),
        )
        val exts = setOf("img", "iso", "bin", "raw")
        val found = linkedMapOf<String, ImageFile>()
        for (root in roots) {
            if (!root.exists()) continue
            val files = root.listFiles { f ->
                f.isFile && f.extension.lowercase() in exts
            } ?: continue
            for (f in files.sortedByDescending { it.lastModified() }) {
                if (!found.containsKey(f.absolutePath)) {
                    found[f.absolutePath] = ImageFile(
                        path = f.absolutePath,
                        name = f.name,
                        sizeMb = f.length() / (1024 * 1024),
                    )
                }
            }
        }
        return found.values.toList()
    }

    /**
     * Mount [imagePath] as a USB mass-storage LUN bound to [udc].
     * When [cdrom] is true the device presents as a CD-ROM drive (needed for bootable ISO).
     */
    fun mount(imagePath: String, udc: String, cdrom: Boolean): CommandResult {
        val cdromFlag = if (cdrom) "y" else "n"
        // '@@' is a placeholder for the shell '$' sign, to avoid Kotlin string templating.
        val script = """
            CFG=`mount -t configfs 2>/dev/null | head -n1 | cut -d' ' -f3`
            [ -z "@@CFG" ] && CFG=/sys/kernel/config
            [ ! -d "@@CFG/usb_gadget" ] && mount -t configfs configfs "@@CFG" 2>/dev/null
            cd "@@CFG/usb_gadget" 2>/dev/null || { echo "no configfs usb_gadget"; exit 1; }
            mkdir -p g1; cd g1
            echo 0x1d6b > idVendor
            echo 0x0104 > idProduct
            echo 0x0100 > bcdUSB
            mkdir -p strings/0x409
            echo "0123456789ABCDEF" > strings/0x409/serialnumber
            echo "DSH-Go" > strings/0x409/manufacturer
            echo "System Flasher" > strings/0x409/product
            mkdir -p configs/c.1/strings/0x409
            echo "UMS" > configs/c.1/strings/0x409/configuration
            mkdir -p functions/mass_storage.usb0
            echo n > functions/mass_storage.usb0/lun.0/ro
            echo y > functions/mass_storage.usb0/lun.0/removable
            echo $cdromFlag > functions/mass_storage.usb0/lun.0/cdrom
            echo '$imagePath' > functions/mass_storage.usb0/lun.0/file
            rm -f configs/c.1/mass_storage.usb0 2>/dev/null
            ln -s functions/mass_storage.usb0 configs/c.1/mass_storage.usb0
            echo '' > UDC 2>/dev/null
            echo '$udc' > UDC
            echo OK
        """.trimIndent().replace("@@", "$")
        return runRoot(script)
    }

    /** Unbind the gadget so the phone returns to normal USB (MTP/charging) mode. */
    fun unmount(): CommandResult {
        val script = """
            echo '' > $gadgetDir/UDC 2>/dev/null || true
            rm -f $gadgetDir/configs/c.1/mass_storage.usb0 2>/dev/null || true
            echo OK
        """.trimIndent()
        return runRoot(script)
    }
}
