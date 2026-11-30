package dev.myewphi.assettypes;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;
import com.hypixel.hytale.codec.codecs.array.ArrayCodec;
import com.hypixel.hytale.codec.schema.metadata.ui.UIEditorSectionStart;
import com.hypixel.hytale.codec.validation.Validators;
import com.hypixel.hytale.math.util.MathUtil;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageCause;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.server.combat.DamageClass;
import it.unimi.dsi.fastutil.objects.*;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;

public class DamageCalculatorWithNumProvider {
    public static final BuilderCodec<DamageCalculatorWithNumProvider> CODEC = BuilderCodec.builder(DamageCalculatorWithNumProvider.class, DamageCalculatorWithNumProvider::new)
            .appendInherited(
                    new KeyedCodec<>("Type", Type.CODEC),
                    (DamageCalculatorWithNumProvider, type) -> DamageCalculatorWithNumProvider.type = type,
                    DamageCalculatorWithNumProvider -> DamageCalculatorWithNumProvider.type,
                    (DamageCalculatorWithNumProvider, parent) -> DamageCalculatorWithNumProvider.type = parent.type
            )
            .add()
            .<DamageClass>appendInherited(
                    new KeyedCodec<>("Class", DamageClass.CODEC), (o, v) -> o.damageClass = v, o -> o.damageClass, (o, p) -> o.damageClass = p.damageClass
            )
            .documentation("The class of the damage being created, used by the damage system to apply modifiers based on equipment of the source.")
            .addValidator(Validators.nonNull())
            .add()
            .appendInherited(
                    new KeyedCodec<>("BaseDamage", new ArrayCodec<>(DamageValueWithNumProvider.CODEC, DamageValueWithNumProvider[]::new)),
                    (calc, value) -> calc.baseDamage = value,
                    calc -> calc.baseDamage,
                    (calc, parent) -> calc.baseDamage = parent.baseDamage
            )
            .add()
            .appendInherited(
                    new KeyedCodec<>("SequentialModifierStep", Codec.FLOAT),
                    (DamageCalculatorWithNumProvider, sequentialModifierStep) -> DamageCalculatorWithNumProvider.sequentialModifierStep = sequentialModifierStep,
                    DamageCalculatorWithNumProvider -> DamageCalculatorWithNumProvider.sequentialModifierStep,
                    (DamageCalculatorWithNumProvider, parent) -> DamageCalculatorWithNumProvider.sequentialModifierStep = parent.sequentialModifierStep
            )
            .add()
            .appendInherited(
                    new KeyedCodec<>("SequentialModifierMinimum", Codec.FLOAT),
                    (DamageCalculatorWithNumProvider, sequentialModifierMinimum) -> DamageCalculatorWithNumProvider.sequentialModifierMinimum = sequentialModifierMinimum,
                    DamageCalculatorWithNumProvider -> DamageCalculatorWithNumProvider.sequentialModifierMinimum,
                    (DamageCalculatorWithNumProvider, parent) -> DamageCalculatorWithNumProvider.sequentialModifierMinimum = parent.sequentialModifierMinimum
            )
            .add()
            .appendInherited(
                    new KeyedCodec<>("RandomPercentageModifier", Codec.FLOAT),
                    (DamageCalculatorWithNumProvider, randomPercentageModifier) -> DamageCalculatorWithNumProvider.randomPercentageModifier = randomPercentageModifier,
                    DamageCalculatorWithNumProvider -> DamageCalculatorWithNumProvider.randomPercentageModifier,
                    (DamageCalculatorWithNumProvider, parent) -> DamageCalculatorWithNumProvider.randomPercentageModifier = parent.randomPercentageModifier
            )
            .addValidator(Validators.greaterThanOrEqual(0.0F))
            .add()
            .afterDecode((asset) -> {

            })
            .build();
    protected Type type = Type.ABSOLUTE;
    @Nonnull
    protected DamageClass damageClass = DamageClass.UNKNOWN;
    
    protected DamageValueWithNumProvider[] baseDamage;
    protected float sequentialModifierStep;
    protected float sequentialModifierMinimum;
    protected float randomPercentageModifier;

    protected DamageCalculatorWithNumProvider() {
    }

    @Nullable
    public Object2FloatMap<DamageCause> calculateDamage(double durationSeconds, InteractionContext context) {
        if (this.baseDamage != null && this.baseDamage.length > 0) {
            Object2FloatMap<DamageCause> outDamage = new Object2FloatOpenHashMap<>(this.baseDamage.length);
            float randomPercentageModifier = MathUtil.randomFloat(-this.randomPercentageModifier, this.randomPercentageModifier);
            Iterator<DamageValueWithNumProvider> damageIterator = Arrays.stream(this.baseDamage).iterator();

            while (damageIterator.hasNext()) {
                DamageValueWithNumProvider entry = damageIterator.next();
                DamageCause damageCause = DamageCause.getAssetMap().getAsset(entry.damageCause);
                float value = (float) entry.numberProvider.calculate(context);
                float damage = this.scaleDamage(durationSeconds, value);
                damage += damage * randomPercentageModifier;
                outDamage.put(damageCause, damage);
            }

            return outDamage;
        } else {
            return null;
        }
    }

    private float scaleDamage(double durationSeconds, float damage) {
        return switch (this.type) {
            case DPS -> (float)durationSeconds * damage;
            case ABSOLUTE -> damage;
        };
    }

    public void computeDamageRange(double durationSeconds, InteractionContext context, @Nonnull float[] out) {
        if (this.baseDamage.length == 0) {
            out[0] = 0.0F;
            out[1] = 0.0F;
        } else {
            float scaled = 0.0F;
            Iterator damageIterator = Arrays.stream(this.baseDamage).iterator();

            while (damageIterator.hasNext()) {
                DamageValueWithNumProvider entry = (DamageValueWithNumProvider) damageIterator.next();
                scaled += this.scaleDamage(durationSeconds, (float) entry.numberProvider.calculate(context));
            }

            out[0] = scaled * (1.0F - this.randomPercentageModifier);
            out[1] = scaled * (1.0F + this.randomPercentageModifier);
        }
    }

    Object2FloatMap<String> damageValueToObject2FloatMap(DamageValueWithNumProvider[] damageValues){
        Object2FloatOpenHashMap<String> map = new Object2FloatOpenHashMap<>();

        for(DamageValueWithNumProvider damageValue : damageValues){
            map.put(damageValue.damageCause, (float) damageValue.numberProvider.calculate(null));
        }

        return map;
    }

    public Type getType() {
        return this.type;
    }

    @Nonnull
    public DamageClass getDamageClass() {
        return this.damageClass;
    }

    public float getSequentialModifierStep() {
        return this.sequentialModifierStep;
    }

    public float getSequentialModifierMinimum() {
        return this.sequentialModifierMinimum;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o instanceof DamageCalculatorWithNumProvider that) {
            if (Double.compare(that.sequentialModifierStep, this.sequentialModifierStep) != 0) {
                return false;
            } else if (Double.compare(that.sequentialModifierMinimum, this.sequentialModifierMinimum) != 0) {
                return false;
            } else if (Double.compare(that.randomPercentageModifier, this.randomPercentageModifier) != 0) {
                return false;
            } else {
                return this.type != that.type ? false : Objects.equals(this.baseDamage, that.baseDamage);
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int result = this.type != null ? this.type.hashCode() : 0;
        result = 31 * result + (this.baseDamage != null ? Arrays.hashCode(this.baseDamage) : 0);
        long temp = Double.doubleToLongBits(this.sequentialModifierStep);
        result = 31 * result + (int)(temp ^ temp >>> 32);
        temp = Double.doubleToLongBits(this.sequentialModifierMinimum);
        result = 31 * result + (int)(temp ^ temp >>> 32);
        temp = Double.doubleToLongBits(this.randomPercentageModifier);
        return 31 * result + (int)(temp ^ temp >>> 32);
    }

    @Nonnull
    @Override
    public String toString() {
        return "DamageCalculatorWithNumProvider{type="
                + this.type
                + ", baseDamage="
                + this.baseDamage
                + ", sequentialModifierStep="
                + this.sequentialModifierStep
                + ", sequentialModifierMinimum="
                + this.sequentialModifierMinimum
                + ", randomPercentageModifier="
                + this.randomPercentageModifier
                + "}";
    }

    public enum Type {
        DPS,
        ABSOLUTE;

        public static final EnumCodec<Type> CODEC = new EnumCodec<>(Type.class);
    }
}
