package com.example.fridge.ui.device

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.fridge.FridgeApp
import com.example.fridge.R
import com.example.fridge.databinding.FragmentDeviceBinding
import com.example.fridge.iot.FridgeMqttManager
import com.example.fridge.iot.FridgeTelemetry
import com.example.fridge.iot.LinkState
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 物联网设备页：MQTT 连接配置、实时传感器数据、远程控制、消息日志。
 * MQTT 连接挂在 Application 上，切 Tab 不会断线。
 */
class DeviceFragment : Fragment() {

    private var _binding: FragmentDeviceBinding? = null
    private val binding get() = _binding!!

    private val manager: FridgeMqttManager
        get() = (requireActivity().application as FridgeApp).mqtt

    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        fillConfig()
        bindActions()
        observeState()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun fillConfig() {
        val cfg = manager.config.value
        binding.inputHost.editText?.setText(cfg.host)
        binding.inputPort.editText?.setText(cfg.port.toString())
        binding.inputDevice.editText?.setText(cfg.deviceId)
        binding.switchLoopback.isChecked = cfg.useLoopback
    }

    private fun bindActions() {
        binding.btnConnect.setOnClickListener {
            if (manager.linkState.value == LinkState.Connected) {
                manager.disconnect()
            } else {
                manager.updateConfig(
                    useLoopback = binding.switchLoopback.isChecked,
                    host = binding.inputHost.editText?.text?.toString().orEmpty(),
                    port = binding.inputPort.editText?.text?.toString()?.toIntOrNull() ?: 1883,
                    deviceId = binding.inputDevice.editText?.text?.toString().orEmpty()
                )
                manager.connect()
            }
        }

        binding.btnCmdCool.setOnClickListener { manager.sendCommand(FridgeMqttManager.CMD_COOL) }
        binding.btnCmdEco.setOnClickListener { manager.sendCommand(FridgeMqttManager.CMD_ECO) }
        binding.btnCmdDefrost.setOnClickListener { manager.sendCommand(FridgeMqttManager.CMD_DEFROST) }
        binding.btnClearLog.setOnClickListener { manager.clearLogs() }

        binding.switchSimulate.setOnCheckedChangeListener { _, checked ->
            if (checked != manager.simulating.value) manager.setSimulating(checked)
        }

        // 手动模拟门磁：开门后温度会上升，持续 60 秒触发告警
        binding.switchSimDoor.setOnCheckedChangeListener { _, checked ->
            if (checked != manager.simulatedDoorOpen.value) manager.setSimulatedDoorOpen(checked)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { manager.linkState.collect { renderLink(it) } }
                launch { manager.telemetry.collect { renderTelemetry(it) } }
                launch { manager.logs.collect { renderLogs(it) } }
                launch {
                    manager.simulating.collect { running ->
                        if (binding.switchSimulate.isChecked != running) {
                            binding.switchSimulate.isChecked = running
                        }
                        // 只有模拟上报运行时才允许操作门磁
                        binding.switchSimDoor.isEnabled = running
                    }
                }
                launch {
                    manager.simulatedDoorOpen.collect { open ->
                        if (binding.switchSimDoor.isChecked != open) {
                            binding.switchSimDoor.isChecked = open
                        }
                    }
                }
            }
        }
    }

    private fun renderLink(state: LinkState) {
        val text = when (state) {
            LinkState.Idle -> getString(R.string.device_status_idle)
            LinkState.Connecting -> getString(R.string.device_status_connecting)
            LinkState.Connected -> getString(R.string.device_status_connected)
            is LinkState.Failed -> getString(R.string.device_status_failed, state.reason)
        }
        val colorRes = when (state) {
            LinkState.Connected -> R.color.status_fresh
            LinkState.Connecting -> R.color.status_soon
            is LinkState.Failed -> R.color.status_expired
            LinkState.Idle -> android.R.color.darker_gray
        }
        binding.textStatus.text = text
        binding.textStatus.setTextColor(ContextCompat.getColor(requireContext(), colorRes))
        binding.btnConnect.setText(
            if (state == LinkState.Connected) R.string.device_disconnect else R.string.device_connect
        )

        val cfg = manager.config.value
        binding.textStatusDetail.text =
            if (cfg.useLoopback) {
                "本地回环 · ${cfg.telemetryTopic}"
            } else {
                "tcp://${cfg.host}:${cfg.port} · ${cfg.telemetryTopic}"
            }

        val editable = state != LinkState.Connected
        binding.inputHost.isEnabled = editable
        binding.inputPort.isEnabled = editable
        binding.inputDevice.isEnabled = editable
        binding.switchLoopback.isEnabled = editable
    }

    private fun renderTelemetry(data: FridgeTelemetry?) {
        if (data == null) {
            binding.textTemperature.text = "--"
            binding.textHumidity.text = getString(R.string.device_humidity, 0)
            binding.textDoor.text = getString(R.string.device_door_closed)
            binding.textMode.text = getString(R.string.device_mode, "-")
            binding.textUpdated.text = getString(R.string.device_no_data)
            return
        }
        binding.textTemperature.text =
            getString(R.string.device_temp_value, String.format(Locale.US, "%.1f", data.temperature))
        binding.textHumidity.text = getString(R.string.device_humidity, data.humidity)
        binding.textDoor.text = getString(
            if (data.doorOpen) R.string.device_door_open else R.string.device_door_closed
        )
        binding.textDoor.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (data.doorOpen) R.color.status_expired else R.color.status_fresh
            )
        )
        binding.textMode.text = getString(R.string.device_mode, data.mode)
        val time = Instant.ofEpochMilli(data.reportedAt)
            .atZone(ZoneId.systemDefault())
            .format(timeFormat)
        binding.textUpdated.text = getString(R.string.device_updated, time)
    }

    private fun renderLogs(logs: List<String>) {
        binding.textLogs.text = if (logs.isEmpty()) {
            getString(R.string.device_log_empty)
        } else {
            logs.joinToString("\n")
        }
    }
}
