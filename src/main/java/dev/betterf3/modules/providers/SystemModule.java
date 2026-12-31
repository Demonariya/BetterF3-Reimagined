package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.core.BetterF3Client;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class SystemModule extends BaseModule {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final int cpuCores = Runtime.getRuntime().availableProcessors();
    private final String javaVersion = System.getProperty("java.version", "unknown");
    private final String osName = System.getProperty("os.name", "unknown") + " (" + System.getProperty("os.arch", "?") + ")";

    public SystemModule() {
        super("system", "System", HudSide.RIGHT, 500);
    }

    @Override
    protected void defineLines() {
        registerLine("java", "Java", true);
        registerLine("os", "OS", true);
        registerLine("cpu", "CPU Threads", true);
        registerLine("mem_used", "Mem Used", true);
        registerLine("mem_alloc", "Mem Allocated", true);
        registerLine("mem_max", "Mem Max", true);
        registerLine("mem_rate", "Alloc Rate", true);
        registerLine("time", "Local Time", true);
    }

    @Override
    protected void collectData(Minecraft client) {
        setLineValue("java", this.javaVersion);
        setLineValue("os", this.osName);
        setLineValue("cpu", this.cpuCores + " logical cores");

        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory();
        long total = rt.totalMemory();
        long free = rt.freeMemory();
        long used = total - free;
        double pct = max > 0L ? (used * 100.0 / max) : 0.0;

        setLineValue("mem_used", FormatUtils.formatBytesWholeMb(used) + " / " + FormatUtils.formatBytesWholeMb(max)
                + " (" + FormatUtils.formatPercent(pct) + ")");
        setLineValue("mem_alloc", FormatUtils.formatBytesWholeMb(total));
        setLineValue("mem_max", FormatUtils.formatBytesWholeMb(max));

        BetterF3Client mod = BetterF3Client.getInstance();
        if (mod != null) {
            setLineValue("mem_rate", FormatUtils.formatDouble(mod.getPerformanceTracker().getAllocationRateMbPerSec(), 1) + " MB/s");
        }
        setLineValue("time", LocalTime.now().format(TIME_FMT));
    }
}
