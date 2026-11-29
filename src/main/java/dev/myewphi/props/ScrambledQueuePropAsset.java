package dev.myewphi.props;

import com.hypixel.hytale.builtin.hytalegenerator.assets.props.PropAsset;
import com.hypixel.hytale.builtin.hytalegenerator.props.EmptyProp;
import com.hypixel.hytale.builtin.hytalegenerator.props.Prop;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;

import javax.annotation.Nonnull;
import java.util.ArrayList;

public class ScrambledQueuePropAsset extends PropAsset {
    @Nonnull
    public static final BuilderCodec<ScrambledQueuePropAsset> CODEC = BuilderCodec.builder(ScrambledQueuePropAsset.class, ScrambledQueuePropAsset::new, PropAsset.ABSTRACT_CODEC)
            .append(
                    new KeyedCodec<>("Props", new ArrayCodec<>(PropAsset.CODEC, PropAsset[]::new), true),
                    (asset, value) -> asset.propAssets = value,
                    asset -> asset.propAssets
            )
            .add()
            .append(new KeyedCodec<>("Seed", Codec.STRING, true), (asset, value) -> asset.seed = value, asset -> asset.seed)
            .add()
            .build();
    private PropAsset[] propAssets = new PropAsset[0];
    private String seed = "";

    @Nonnull
    @Override
    public Prop build(@Nonnull PropAsset.Argument argument) {
        if (super.skip()) {
            return EmptyProp.INSTANCE;
        }

        PropAsset.Argument childArgument = new PropAsset.Argument(argument);
        childArgument.parentSeed = argument.parentSeed.child(this.seed);

        ArrayList<Prop> props = new ArrayList<>(this.propAssets.length);

        for (PropAsset asset : this.propAssets) {
            props.add(asset.build(argument));
        }

        return new ScrambledQueueProp(props, childArgument.parentSeed.createSupplier().get());
    }

    @Override
    public void cleanUp() {
        for (PropAsset propAsset : this.propAssets) {
            propAsset.cleanUp();
        }
    }
}
