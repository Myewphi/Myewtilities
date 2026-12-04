package dev.myewphi.assettypes.numberproviders;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetCodecMapCodec;
import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import dev.myewphi.assettypes.DamageValueWithNumProvider;

import javax.annotation.Nonnull;

public abstract class NumberProvider implements JsonAssetWithMap<String, DefaultAssetMap<String, NumberProvider>> {

    public static final String ASSET_PATH = "Asset/NumberProvider";
    private static AssetStore<String, NumberProvider, DefaultAssetMap<String, NumberProvider>> ASSET_STORE;
    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(NumberProvider::getAssetStore));

    protected String id;
    protected AssetExtraInfo.Data data;

    @Nonnull
    public static final AssetCodecMapCodec<String, NumberProvider> CODEC = new AssetCodecMapCodec<>(
            Codec.STRING,
            (t, k) -> t.id = k, t -> t.id,
            (t, data) -> t.data = data, t -> t.data
    );
    @Nonnull
    public static final Codec<String> CHILD_ASSET_CODEC = new ContainedAssetCodec<>(NumberProvider.class, CODEC);

    @Nonnull
    public static AssetStore<String, NumberProvider, DefaultAssetMap<String, NumberProvider>> getAssetStore() {
        if (ASSET_STORE == null) {
            ASSET_STORE = AssetRegistry.getAssetStore(NumberProvider.class);
        }

        return ASSET_STORE;
    }
    public static DefaultAssetMap<String, NumberProvider> getAssetMap() {
        return (DefaultAssetMap<String, NumberProvider>)getAssetStore().getAssetMap();
    }

    public NumberProvider() {
    }

    public NumberProvider(@Nonnull String id) {
        this.id = id;
    }

    public String getId() {
        return this.id;
    }

    public abstract double calculate(InteractionContext context);
}
