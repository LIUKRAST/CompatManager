package net.liukrast.compat;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * A helper to create compatibility mixins.
 * Create a subfolder {@code compat} inside your mixin folder, then create a subfolder with the compatibility mod ID.
 * That mixin will only be loaded if the specified mod ID is found
 * */
public interface CompatMixinPlugin extends IMixinConfigPlugin {
    /**
     * @return the mixin package received in {@link #onLoad(String)}, or {@code null} if it was not stored
     * */
    default String getMixinPackage() {
        return null;
    }

    @Override
    default boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String id = compatModId(getMixinPackage(), mixinClassName);
        if(id == null) return true;
        if(LoadingModList.get() != null) return LoadingModList.get().getModFileById(id) != null;
        return ModList.get().isLoaded(id);
    }

    /**
     * @return the mod ID of the {@code compat} subfolder the mixin is in, or {@code null} if it is not a compat mixin
     * */
    static String compatModId(String mixinPackage, String mixinClassName) {
        String name = mixinClassName.replace('/', '.');
        if(mixinPackage != null) {
            String prefix = mixinPackage.replace('/', '.') + ".";
            if(name.startsWith(prefix)) name = name.substring(prefix.length());
        }
        String[] pack = name.split("\\.");
        if(pack.length == 0 || !pack[0].equals("compat")) return null;
        if(pack.length < 3) throw new IllegalStateException("Mixin found " + mixinClassName + " which is in the compat package but not in any mod subfolder");
        return pack[1];
    }

    class Default implements CompatMixinPlugin {
        private String mixinPackage;

        @Override
        public void onLoad(String mixinPackage) {
            this.mixinPackage = mixinPackage;
        }

        @Override
        public String getMixinPackage() {
            return mixinPackage;
        }

        @Override
        public String getRefMapperConfig() {
            return null;
        }

        @Override
        public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

        }

        @Override
        public List<String> getMixins() {
            return null;
        }

        @Override
        public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        }

        @Override
        public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        }
    }
}
