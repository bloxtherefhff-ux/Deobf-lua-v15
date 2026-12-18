package dev.carter.amongustoolkit;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
public final class RootDiagnostics {
    private RootDiagnostics() {}
    public static String check() {
        StringBuilder out = new StringBuilder("Root access: ");
        try {
            Process p = new ProcessBuilder("su", "-c", "id").redirectErrorStream(true).start();
            if (!p.waitFor(3, TimeUnit.SECONDS)) { p.destroyForcibly(); return "Root check timed out."; }
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = r.readLine();
            if (p.exitValue() == 0 && line != null && line.contains("uid=0")) out.append("granted\n").append(line);
            else out.append("not granted");
        } catch (Exception e) { out.append("unavailable: ").append(e.getClass().getSimpleName()); }
        out.append("\nKernelSU path: ").append(new java.io.File("/data/adb/ksu").exists() ? "detected" : "not confirmed");
        out.append("\nKrizygisk: check module status in KernelSU Next; this app does not infer injection status.");
        return out.toString();
    }
}