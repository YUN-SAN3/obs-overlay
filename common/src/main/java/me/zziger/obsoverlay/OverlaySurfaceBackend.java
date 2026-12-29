package me.zziger.obsoverlay;

import com.mojang.renderpearl.api.device.GpuSurface;
import com.mojang.renderpearl.api.device.SurfaceException;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.backend.api.CommandEncoderBackend;
import com.mojang.renderpearl.backend.api.GpuSurfaceBackend;
import com.mojang.renderpearl.backend.opengl.GlCommandEncoder;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.Set;

/**
 * Backend for the overlay's own {@link GpuSurface}.
 *
     * <p>The main game presents via {@code Minecraft.windowSurface} (a {@link GpuSurface} wrapping
     * {@code GlSurface}): after rendering the frame it blits the main render target onto the window's
     * back buffer, then {@code present()} swaps the window buffers. This backend mirrors that
 * surface contract for the overlay framebuffer: {@code blitFromTexture} uses the exact same
 * {@link GlCommandEncoder#presentTexture} path as {@link GlSurface}, but it is driven from the
 * {@code wglSwapBuffers} hook — i.e. after OBS captured the frame — so the overlay is composited
 * only for the player, not for the capture.
 *
 * <p>Only the OpenGL backend is supported today.
 */
public class OverlaySurfaceBackend implements GpuSurfaceBackend {
    private final long windowHandle;
    private int width;
    private int height;

    public OverlaySurfaceBackend(long windowHandle) {
        this.windowHandle = windowHandle;
    }

    @Override
    public boolean isDXGI() {
        return false;
    }

    @Override
    public void configure(GpuSurface.Configuration config) throws SurfaceException {
        this.width = config.width();
        this.height = config.height();
    }

    @Override
    public boolean isSuboptimal() {
        return false;
    }

    @Override
    public void acquireNextTexture() throws SurfaceException {
        // Not a real swapchain — there is nothing to acquire.
    }

    @Override
    public void blitFromTexture(CommandEncoderBackend commandEncoder, GpuTextureView textureView) {
        if (commandEncoder instanceof GlCommandEncoder glCommandEncoder) {
            // Blit the overlay framebuffer onto the window back buffer, exactly like
            // GlSurface.blitFromTexture does for the main render target.
            glCommandEncoder.presentTexture(this.windowHandle, textureView, this.width, this.height);
        } else {
            throw new UnsupportedOperationException(
                    "Overlay surface only supports the OpenGL backend, got " + commandEncoder.getClass().getName());
        }
    }

    @Override
    public void present() {
        // The main windowSurface performs the actual buffer swap.
    }

    @Override
    public void close() {
        // Nothing to release.
    }

    @Override
    @NonNull
    public Collection<GpuSurface.PresentMode> supportedPresentModes() {
        return Set.of(GpuSurface.PresentMode.IMMEDIATE);
    }
}
