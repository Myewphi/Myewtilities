package dev.myewphi;

import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.IndexedLookupTableAssetMap;
import com.hypixel.hytale.builtin.hytalegenerator.assets.props.PropAsset;
import com.hypixel.hytale.server.core.asset.HytaleAssetStore;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import dev.myewphi.assettypes.DamageCalculatorWithNumProvider;
import dev.myewphi.assettypes.DamageValueWithNumProvider;
import dev.myewphi.assettypes.numberproviders.ConstantNumberProvider;
import dev.myewphi.assettypes.numberproviders.NumberProvider;
import dev.myewphi.assettypes.TestAssetType;
import dev.myewphi.assettypes.numberproviders.RandomNumberProvider;
import dev.myewphi.commands.ExampleCommand;
import dev.myewphi.config.ExampleConfig;
import dev.myewphi.events.ExampleEvent;
import dev.myewphi.interactions.alternates.DamageEntityWithNumProviderInteraction;
import dev.myewphi.interactions.alternates.FixedChangeStatInteraction;
import dev.myewphi.interactions.alternates.FixedStatsConditionInteraction;
import dev.myewphi.interactions.IncrementInteraction;
import dev.myewphi.interactions.SendNumberProviderMessage;
import dev.myewphi.props.ScrambledQueuePropAsset;
import dev.myewphi.systems.MyewtilityDamageCalculatorSystems;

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
//        config.save();
//        this.getCommandRegistry().registerCommand(new ExampleCommand("example", "An example command"));
//        if (getConfig().get().isEnabledWelcomeMessage()) {
//            this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ExampleEvent::onPlayerReady);
//        }

        //DAMAGE VALUE WITH NUM PROVIDER
        this.getAssetRegistry()
                .register(
                        HytaleAssetStore.builder(DamageValueWithNumProvider.class, new DefaultAssetMap<>())
                                .setPath(DamageValueWithNumProvider.ASSET_PATH)
                                .setCodec(DamageValueWithNumProvider.CODEC)
                                .setKeyFunction(DamageValueWithNumProvider::getId)
                                .build()
                );

        //NUMBER PROVIDER
        this.getAssetRegistry()
                .register(
                        HytaleAssetStore.builder(NumberProvider.class, new DefaultAssetMap<>())
                                .setPath(NumberProvider.ASSET_PATH)
                                .setCodec(NumberProvider.CODEC)
                                .setKeyFunction(NumberProvider::getId)
                                .build()
                );

        this.getCodecRegistry(Interaction.CODEC).register("FixedChangeStat", FixedChangeStatInteraction.class, FixedChangeStatInteraction.CODEC);
        this.getCodecRegistry(Interaction.CODEC).register("FixedStatsCondition", FixedStatsConditionInteraction.class, FixedStatsConditionInteraction.CODEC);
        this.getCodecRegistry(Interaction.CODEC).register("DamageEntityWithNumProvider", DamageEntityWithNumProviderInteraction.class, DamageEntityWithNumProviderInteraction.CODEC);

        this.getCodecRegistry(Interaction.CODEC).register("IncrementTest", IncrementInteraction.class, IncrementInteraction.CODEC);
        this.getCodecRegistry(Interaction.CODEC).register("SendMessageWithNumProvider", SendNumberProviderMessage.class, SendNumberProviderMessage.CODEC);

        this.getCodecRegistry(NumberProvider.CODEC).register("Constant", ConstantNumberProvider.class, ConstantNumberProvider.CODEC);
        this.getCodecRegistry(NumberProvider.CODEC).register("Random", RandomNumberProvider.class, RandomNumberProvider.CODEC);

        this.getCodecRegistry(PropAsset.CODEC).register("ScrambledQueue", ScrambledQueuePropAsset.class, ScrambledQueuePropAsset.CODEC);
    }

    public static Config<ExampleConfig> getConfig() {
        return config;
    }
}