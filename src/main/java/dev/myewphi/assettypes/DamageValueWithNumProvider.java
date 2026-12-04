package dev.myewphi.assettypes;

import com.hypixel.hytale.assetstore.AssetExtraInfo;
import com.hypixel.hytale.assetstore.AssetStore;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import dev.myewphi.assettypes.numberproviders.NumberProvider;

public class DamageValueWithNumProvider implements JsonAssetWithMap<String, DefaultAssetMap<String, DamageValueWithNumProvider>> {
    public static final String ASSET_PATH = "Asset/DamageValueWithNumProvider";
    private static AssetStore<String, DamageValueWithNumProvider, DefaultAssetMap<String, DamageValueWithNumProvider>> ASSET_STORE;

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
            .addValidator(Validators.nonNull())
            .add()
            .appendInherited(
                    new KeyedCodec<>("Value", NumberProvider.CHILD_ASSET_CODEC),
                    (asset, s) -> asset.numberProviderId = s,
                    asset -> asset.numberProviderId,
                    (asset, parent) -> asset.numberProviderId = parent.numberProviderId
            )
            .addValidator(Validators.nonNull())
            .add()
            .build();

    protected String damageCause;
    protected String numberProviderId;

    public DamageValueWithNumProvider(String id) {
        this.id = id;
    }

    protected DamageValueWithNumProvider() {
    }

    public String getId() {
        return this.id;
    }
}
