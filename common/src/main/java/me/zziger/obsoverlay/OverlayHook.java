package me.zziger.obsoverlay;

import com.sun.jna.Function;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;
import me.zziger.obsoverlay.error.OverlayHookException;
import me.zziger.obsoverlay.modules.Kernel32;
import me.zziger.obsoverlay.modules.MinHook;
import org.apache.commons.io.IOUtils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;


public class OverlayHook {
    private static boolean libraryInitialized = false;
    private static PointerByReference reference;
    private static final ArrayList<Handler> handlerList = new ArrayList<>();
    private static MinHook minHook;
    // JNA callbacks are only weakly referenced by native code. Keep strong
    // references for as long as the hook is installed.
    private static MinHook.GlSwapWindow sdlSwapCallback;
    private static MinHook.wglSwapBuffers wglSwapCallback;

    public interface Handler {
        void run();
    }

    public static void subscribe(Handler handler) {
        handlerList.add(handler);
    }

    public static void unsubscribe(Handler handler) {
        handlerList.remove(handler);
    }

    public static MinHook getMinHook() {
        if (minHook == null) return minHook = Native.load("MinHook", MinHook.class);
        return minHook;
    }

    public static void init() {
        if (libraryInitialized) return;
        initLibrary();
        initHook();
        libraryInitialized = true;
    }

    private static void initLibrary() {
        if (!System.getProperty("os.name").toLowerCase().contains("win")) {
            throw new OverlayHookException("OBS Overlay is only supported on Windows");
        }

        String arch = System.getProperty("os.arch").toLowerCase();

        if (arch.contains("aarch")) {
            throw new OverlayHookException("OBS Overlay is only supported on x64 and x86 systems");
        }

        boolean is64 = arch.equals("x86_64") || arch.equals("amd64") || arch.equals("x64") || arch.equals("ia64");
        InputStream libFile = OBSOverlay.class.getResourceAsStream(is64 ? "/lib/MinHook.x64.dll" : "/lib/MinHook.x86.dll");
        if (libFile == null) {
            throw new OverlayHookException("Failed to get MinHook dll");
        }

        File nativeDir = OverlayEnvironment.getGameFolder().resolve("native").toFile();
        File copyLibFile = new File(nativeDir, "MinHook.dll");
        nativeDir.mkdir();

        try {
            FileOutputStream fos = new FileOutputStream(copyLibFile);
            copyLibFile.createNewFile();
            IOUtils.copy(libFile, fos);
            fos.close();
        } catch (IOException e) {
            throw new OverlayHookException("Failed to copy dependency dll");
        }

        System.setProperty("jna.library.path", nativeDir.getAbsolutePath());
        OBSOverlay.LOGGER.info("Copied dependency DLL successfully");
    }

    private static void initHook() {
        // Minecraft 26.4 presents OpenGL frames through SDL3 -> GDI32 ->
        // gdi32full. OBS hooks the public GDI32 entry point and captures the
        // frame before forwarding to gdi32full. Hooking the inner gdi32full
        // implementation makes our overlay run AFTER OBS captured the main
        // frame but BEFORE the buffer is actually swapped, so the overlay is
        // visible on screen without leaking into the stream.
        //
        // Fall back to the public GDI32 entry point, wglSwapBuffers and SDL in
        // that order if the inner implementation is unavailable.
        String hookTarget = "gdi32full.dll!SwapBuffers";
        Pointer proc = findProc("gdi32full.dll", "SwapBuffers");
        if (proc == null) {
            hookTarget = "gdi32.dll!SwapBuffers";
            proc = findProc("gdi32.dll", "SwapBuffers");
        }
        if (proc == null) {
            hookTarget = "opengl32.dll!wglSwapBuffers";
            proc = findProc("opengl32.dll", "wglSwapBuffers");
        }
        if (proc == null) {
            hookTarget = "SDL3.dll!SDL_GL_SwapWindow";
            proc = findProc("SDL3.dll", "SDL_GL_SwapWindow");
        }
        if (proc == null) {
            throw new OverlayHookException("Failed to locate the window buffer swap function");
        }

        try {
            MinHook minhook = getMinHook();
            checkHookResult("MH_Initialize", minhook.MH_Initialize());
            reference = new PointerByReference();

            if (hookTarget.startsWith("SDL3.dll!")) {
                sdlSwapCallback = (window) -> {
                    handlerList.forEach(Handler::run);
                    Function origFunction = Function.getFunction(reference.getValue(), Function.C_CONVENTION);
                    return (boolean) origFunction.invoke(Boolean.class, new Object[]{window});
                };
                checkHookResult("MH_CreateHook", minhook.MH_CreateHook(proc, sdlSwapCallback, reference));
            } else {
                wglSwapCallback = (hDc) -> {
                    handlerList.forEach(Handler::run);
                    Function origFunction = Function.getFunction(reference.getValue(), Function.ALT_CONVENTION);
                    return (boolean) origFunction.invoke(Boolean.class, new Object[]{hDc});
                };
                checkHookResult("MH_CreateHook", minhook.MH_CreateHook(proc, wglSwapCallback, reference));
            }
            checkHookResult("MH_EnableHook", minhook.MH_EnableHook(proc));
            OBSOverlay.LOGGER.info("Installed overlay present hook on {}", hookTarget);
        } catch (Exception e) {
            OBSOverlay.LOGGER.error("Failed to initialize MinHook");
            throw e;
        }
    }

    private static Pointer findProc(String moduleName, String procName) {
        Pointer module = Kernel32.INSTANCE.GetModuleHandleA(moduleName);
        return module == null ? null : Kernel32.INSTANCE.GetProcAddress(module, procName);
    }

    private static void checkHookResult(String operation, int status) {
        if (status != 0) {
            throw new OverlayHookException(operation + " failed with MinHook status " + status);
        }
    }

}
