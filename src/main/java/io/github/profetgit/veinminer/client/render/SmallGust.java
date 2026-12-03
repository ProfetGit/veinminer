package io.github.profetgit.veinminer.client.render;

//? if <1.20.5 {
/*import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

// The small gust of newer versions, with the mod's own sprites: same size, lifetime, stillness and full brightness. A client-only
// particle, so nothing is registered and clients without the mod can still join.
public final class SmallGust extends TextureSheetParticle {
    private static final int FRAMES = 7;

    private SmallGust(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
        lifetime = 12 + random.nextInt(4);
        quadSize = 0.15f;
        frame();
    }

    public static void spawn(double x, double y, double z) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) mc.particleEngine.add(new SmallGust(mc.level, x, y, z));
    }

    private void frame() {
        TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        TextureAtlasSprite sprite = atlas.getSprite(new ResourceLocation("veinminer", "gust_" + Math.min(FRAMES - 1, age * (FRAMES - 1) / lifetime)));
        setSprite(sprite);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_LIT;
    }

    @Override
    protected int getLightColor(float partial) {
        return 0xF000F0;
    }

    @Override
    public void tick() {
        if (age++ >= lifetime) remove();
        else frame();
    }
}
*///?} else {
final class SmallGust {
}
//?}
