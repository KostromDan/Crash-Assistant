package dev.kostromdan.mods.crash_assistant.common.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.kostromdan.mods.crash_assistant.common_config.communication.ProcessSignalIO;
import dev.kostromdan.mods.crash_assistant.common_config.loading_utils.JarInJarHelper;

public interface CurrentGPUDetector {
    static void writeCurrentGPU() {
        try {
            var device = RenderSystem.tryGetDevice();
            if (device != null) {
                ProcessSignalIO.post("renderer", device.getDeviceInfo().name());
            }
        } catch (Throwable e) {
            JarInJarHelper.LOGGER.error("Failed to get gpu name: ", e);
        }
    }
}
