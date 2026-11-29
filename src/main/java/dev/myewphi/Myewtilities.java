package dev.myewphi;

import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.builtin.hytalegenerator.assets.props.PropAsset;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import dev.myewphi.assettypes.TestAssetType;
import dev.myewphi.commands.ExampleCommand;
import dev.myewphi.config.ExampleConfig;
import dev.myewphi.events.ExampleEvent;
import dev.myewphi.interactions.FixedChangeStatInteraction;
import dev.myewphi.interactions.FixedStatsConditionInteraction;
import dev.myewphi.interactions.IncrementInteraction;
import dev.myewphi.props.ScrambledQueueProp;
import dev.myewphi.props.ScrambledQueuePropAsset;

import javax.annotation.Nonnull;

public class Myewtilities extends JavaPlugin {

    public static String MOD_ID = "Myewtilities";
    private static Config<ExampleConfig> config = null;

    public Myewtilities(@Nonnull JavaPluginInit init) {
        super(init);
        config = this.withConfig("example_config", ExampleConfig.CODEC);
    }

    @Override
    protected void setup() {
        config.save();
        this.getCommandRegistry().registerCommand(new ExampleCommand("example", "An example command"));
        if (getConfig().get().isEnabledWelcomeMessage()) {
            this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ExampleEvent::onPlayerReady);
        }

        this.getCodecRegistry(Interaction.CODEC).register("FixedChangeStat", FixedChangeStatInteraction.class, FixedChangeStatInteraction.CODEC);
        this.getCodecRegistry(Interaction.CODEC).register("FixedStatsCondition", FixedStatsConditionInteraction.class, FixedStatsConditionInteraction.CODEC);
        this.getCodecRegistry(Interaction.CODEC).register("IncrementTest", IncrementInteraction.class, IncrementInteraction.CODEC);
        this.getCodecRegistry(PropAsset.CODEC).register("ScrambledQueue", ScrambledQueuePropAsset.class, ScrambledQueuePropAsset.CODEC);

        // Register in the plugin
        this.getAssetRegistry()
                .register(
                        HytaleAssetStore.builder(TestAssetType.class, new DefaultAssetMap<>())
                                .setPath(TestAssetType.ASSET_PATH)
                                .setCodec(TestAssetType.CODEC)
                                .setKeyFunction(TestAssetType::getId)
                                .setReplaceOnRemove(TestAssetType::new)
                                .build()
                );
    }

    public static Config<ExampleConfig> getConfig() {
        return config;
    }
}