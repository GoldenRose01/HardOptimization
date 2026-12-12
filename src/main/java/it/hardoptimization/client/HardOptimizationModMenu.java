package it.hardoptimization.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Mod Menu entry point: a Cloth Config screen when Cloth Config is installed, otherwise a short notice. */
public final class HardOptimizationModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> FabricLoader.getInstance().isModLoaded("cloth-config")
                ? HardOptimizationClothScreen.create(parent)
                : new NoClothScreen(parent);
    }

    private static final class NoClothScreen extends Screen {
        private final Screen parent;

        private NoClothScreen(Screen parent) {
            super(Component.literal("HardOptimization"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int width = Math.min(320, this.width - 20);
            int x = (this.width - width) / 2;
            int y = this.height / 2;
            addRenderableWidget(new StringWidget(x, y - 24, width, 20,
                    Component.literal("Install Cloth Config to edit these settings in the game."), font));
            addRenderableWidget(new StringWidget(x, y - 4, width, 20,
                    Component.literal("Or edit config/hardoptimization.json directly."), font));
            addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                    .bounds((this.width - 150) / 2, y + 22, 150, 20).build());
        }

        @Override
        public void onClose() {
            minecraft.setScreenAndShow(parent);
        }
    }
}
