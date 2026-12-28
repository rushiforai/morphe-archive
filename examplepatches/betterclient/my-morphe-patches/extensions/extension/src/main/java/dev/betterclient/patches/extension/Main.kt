package dev.betterclient.patches.extension

import android.app.Activity
import android.app.Application
import com.nothing.base.util.AppGlobals
import com.nothing.base.util.ext.DataExtKt
import com.nothing.device.IOTDevice
import com.nothing.device.IOTDeviceManager
import com.nothing.forretress.core.equalizer.EqualizerViewModel
import com.nothing.protocol.device.TWSDevice
import com.nothing.protocol.device.TWSDeviceBuilder

object Main {
    val queryConstantsClass = Class.forName("com.nothing.base.protocol.constant.ProtocolConstant\$Query")
    val getCustomEqValueCmd = queryConstantsClass
        .getField("GET_CUSTOM_EQ_VALUE")
        .getInt(null)

    private val forretressDevices = setOf(
        "com.nothing.forretress.core.device.IOTForretressGreen",
        "com.nothing.forretress.core.device.IOTForretressBlack",
        "com.nothing.forretress.core.device.IOTForretressWhite",
    )

    @JvmStatic
    fun fixEqPayload(payload: ByteArray?): ByteArray? {
        if (payload == null || payload.size < 2) return payload
        var count = payload[1].toInt() and 0xff
        if (count == 0) count = 3
        val expected = 6 + count * 13
        val missing = expected - payload.size
        if (missing !in 1..4) return payload
        val fixed = payload.copyOf(expected)
        val quality = byteArrayOf(0x00, 0x00, 0x80.toByte(), 0x3f)
        System.arraycopy(quality, 4 - missing, fixed, payload.size, missing)
        return fixed
    }

    @JvmStatic
    fun spoofAdvanceEQ(thisObject: IOTDevice): Boolean {
        val productId = thisObject.productId
        val clsName = thisObject.javaClass.name

        return productId == "B175" || clsName in forretressDevices
    }

    @JvmStatic
    fun startEqualizer(activity: Activity) {
        activity.startActivity(android.content.Intent(activity, Class.forName("com.nothing.earbase.equalizer.activity.BaseEqualiserActivity")))
    }

    @JvmStatic
    fun wrapCmdList(map: HashMap<Int, Int>): HashMap<Int, Int> {
        map[getCustomEqValueCmd] = getCustomEqValueCmd
        return map
    }

    private fun isForretress(device: TWSDevice): Boolean {
        return runCatching {
            val address = device.address
            val manager = IOTDeviceManager.INSTANCE
            val iotDevice = manager.getIOTDeviceByMacAddress(address)
            iotDevice.productId == "B175"
        }.getOrDefault(false)
    }

    private fun eqPayload(type: Int): ByteArray {
        return runCatching {
            DataExtKt.`toByteArray$default`(type, 0, 1, null)
        }.getOrElse { byteArrayOf(type.toByte()) }
    }

    private fun buildEqModeBuilder(device: TWSDevice, type: Int, setCommand: Int, getCommand: Int): Any {
        val builder = TWSDeviceBuilder(device)
        builder.setSetCommand(setCommand)
        builder.setSetPayload(eqPayload(type))
        builder.getCommand(getCommand)
        return builder
    }

    @JvmStatic
    fun eQMode(device: TWSDevice, type: Int): Any {
        return if (isForretress(device)) {
            buildEqModeBuilder(device, type, 0xf01d, 0xc050)
        } else {
            buildEqModeBuilder(device, type, 0xf010, 0xc01f)
        }
    }

    @JvmStatic
    fun forretressSimpleEQItems(original: List<*>, isSystemPage: Boolean): List<*> {
        return runCatching {
            val app = AppGlobals.INSTANCE.get()
            val viewModel = EqualizerViewModel(app)

            viewModel.setSystemPage(isSystemPage)
            viewModel.initSoundTypes()
            viewModel.equalizerTypes
        }.getOrDefault(original)
    }
}