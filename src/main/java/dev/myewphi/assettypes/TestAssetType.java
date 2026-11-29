package dev.myewphi.assettypes;

import com.hypixel.hytale.assetstore.*;
import com.hypixel.hytale.assetstore.codec.AssetBuilderCodec;
import com.hypixel.hytale.assetstore.map.DefaultAssetMap;
import com.hypixel.hytale.assetstore.map.JsonAssetWithMap;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.validation.ValidatorCache;
import com.hypixel.hytale.server.core.asset.common.CommonAssetValidator;

public class TestAssetType implements JsonAssetWithMap<String, DefaultAssetMap<String, TestAssetType>> {

    public static final String ASSET_PATH = "Asset/TestAsset";
    private static AssetStore<String, TestAssetType, DefaultAssetMap<String, TestAssetType>> ASSET_STORE;
    public static final ValidatorCache<String> VALIDATOR_CACHE = new ValidatorCache<>(new AssetKeyValidator<>(TestAssetType::getAssetStore));

    protected String id;
    private AssetExtraInfo.Data data;
    protected String icon;

    public static final AssetBuilderCodec<String, TestAssetType> CODEC = AssetBuilderCodec.builder(
                    TestAssetType.class,
                    TestAssetType::new,
                    Codec.STRING,
                    (asset, k) -> asset.id = k,
                    asset -> asset.id,
                    (asset, data) -> asset.data = data,
                    asset -> asset.data
            )
            .appendInherited(
                    new KeyedCodec<>("Icon", Codec.STRING),
                    (asset, s) -> asset.icon = s,
                    asset -> asset.icon,
                    (asset, parent) -> asset.icon = parent.icon
            )
            .addValidator(CommonAssetValidator.ICON_RESOURCE)
            .add()
            .build();


    public TestAssetType(String id, String icon) {
        this.id = id;
        this.icon = icon;
    }

    protected TestAssetType() {
    }

    public TestAssetType(String s) {

    }

    public static AssetStore<String, TestAssetType, DefaultAssetMap<String, TestAssetType>> getAssetStore() {
        if (ASSET_STORE == null) {
            ASSET_STORE = AssetRegistry.getAssetStore(TestAssetType.class);
        }

        return ASSET_STORE;
    }

    public static DefaultAssetMap<String, TestAssetType> getAssetMap() {
        return (DefaultAssetMap<String, TestAssetType>)getAssetStore().getAssetMap();
    }

    public String getId() {
        return this.id;
    }

    public String getIcon() {
        return this.icon;
    }
}
