package dev.betterf3.modules.providers;

import dev.betterf3.configuration.HudSide;
import dev.betterf3.core.BetterF3Client;
import dev.betterf3.modules.BaseModule;
import dev.betterf3.utilities.FormatUtils;
import net.minecraft.client.Minecraft;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class SystemModule extends BaseModule {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Pattern WIN_BUILD_PATTERN = Pattern.compile("\\b10\\.0\\.(\\d+)\\b");

    private final int cpuCores = Runtime.getRuntime().availableProcessors();
    private final String javaVersion = System.getProperty("java.version", "unknown");
    private final String osDisplay = detectOsDisplayName();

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
        setLineValue("os", this.osDisplay);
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
            double rate = mod.getPerformanceTracker().getAllocationRateMbPerSec();
            setLineValue("mem_rate", rate >= 0.0 ? (FormatUtils.formatDouble(rate, 1) + " MB/s") : "Sampling...");
        }
        setLineValue("time", LocalTime.now().format(TIME_FMT));
    }

    /**
     * Resolves Windows 11 accurately once at startup (build >= 22000), since OpenJDK often
     * reports os.name="Windows 10" due to legacy manifest compatibility.
     */
    private static String detectOsDisplayName() {
        String name = System.getProperty("os.name", "unknown");
        String arch = System.getProperty("os.arch", "?");
        if ("Windows 10".equalsIgnoreCase(name)) {
            int build = detectWindowsBuildNumber();
            if (build >= 22000) {
                return "Windows 11 build " + build + " (" + arch + ")";
            } else if (build > 0) {
                return "Windows 10 build " + build + " (" + arch + ")";
            }
        }
        return name + " (" + arch + ")";
    }

    private static int detectWindowsBuildNumber() {
        try {
            Process proc = new ProcessBuilder("cmd", "/c", "ver")
                    .redirectErrorStream(true)
                    .start();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    Matcher m = WIN_BUILD_PATTERN.matcher(line);
                    if (m.find()) {
                        return Integer.parseInt(m.group(1));
                    }
                }
            }
            proc.waitFor();
        } catch (Exception ignored) {
            // Fall back silently to os.name
        }
        return -1;
    }
}
