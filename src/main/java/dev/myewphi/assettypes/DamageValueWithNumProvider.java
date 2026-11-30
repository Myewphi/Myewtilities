package dev.myewphi.assettypes;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetKeyValidator;
import com.hypixel.hytale.assetstore.AssetRegistry;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.codec.ContainedAssetCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import dev.myewphi.assettypes.numberproviders.NumberProvider;
import org.bson.types.Code;

import javax.annotation.Nonnull;

public class DamageValueWithNumProvider implements JsonAssetWithMap<String, DefaultAssetMap<String, DamageValueWithNumProvider>> {
    public static final String ASSET_PATH = "Asset/DamageValueWithNumProvider";
    private static AssetStore<String, DamageValueWithNumProvider, DefaultAssetMap<String, DamageValueWithNumProvider>> ASSET_STORE;
    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(DamageValueWithNumProvider::getAssetStore));

    protected String id;
    private AssetExtraInfo.Data data;

    public static final AssetBuilderCodec<String, DamageValueWithNumProvider> CODEC = AssetBuilderCodec.builder(
                    DamageValueWithNumProvider.class,
                    DamageValueWithNumProvider::new,
                    Codec.STRING,
                    (asset, k) -> asset.id = k,
                    asset -> asset.id,
                    (asset, data) -> asset.data = data,
                    asset -> asset.data
            )
            .appendInherited(
                    new KeyedCodec<>("DamageCause", Codec.STRING),
                    (asset, s) -> asset.damageCause = s,
                    asset -> asset.damageCause,
                    (asset, parent) -> asset.damageCause = parent.damageCause
            )
            .addValidator(DamageCause.VALIDATOR_CACHE.getValidator())
            .add()
            .appendInherited(
                    new KeyedCodec<>("Value", NumberProvider.CODEC),
                    (asset, s) -> asset.numberProvider = s,
                    asset -> asset.numberProvider,
                    (asset, parent) -> asset.numberProvider = parent.numberProvider
            )
            .add()
            .build();
    @Nonnull
    public static final Codec<String> CHILD_ASSET_CODEC = new ContainedAssetCodec<>(DamageValueWithNumProvider.class, CODEC);
    @Nonnull
    public static final Codec<String[]> CHILD_ASSET_CODEC_ARRAY = new ArrayCodec<>(CHILD_ASSET_CODEC, String[]::new);

    protected String damageCause;
    protected NumberProvider numberProvider;

    public DamageValueWithNumProvider(String id) {
        this.id = id;
    }

    protected DamageValueWithNumProvider() {
    }

    public static AssetStore<String, DamageValueWithNumProvider, DefaultAssetMap<String, DamageValueWithNumProvider>> getAssetStore() {
        if (ASSET_STORE == null) {
            ASSET_STORE = AssetRegistry.getAssetStore(DamageValueWithNumProvider.class);
        }

        return ASSET_STORE;
    }

    public static DefaultAssetMap<String, DamageValueWithNumProvider> getAssetMap() {
        return (DefaultAssetMap<String, DamageValueWithNumProvider>)getAssetStore().getAssetMap();
    }

    public String getId() {
        return this.id;
    }
}
