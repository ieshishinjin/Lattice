package cn.kycraft.lattice.registration.stages;

import net.minecraft.Util;
import cn.kycraft.lattice.compat.network.PayloadRegistrar;

import java.util.function.Function;

public class PayloadRegistrationStage {
    private final Function<String, PayloadRegistrar> registrarFunction;

    public PayloadRegistrationStage(Function<String, PayloadRegistrar> registrarFunction) {
        this.registrarFunction = Util.memoize(registrarFunction);
    }

    public PayloadRegistrar getRegistrar(String version) {
        return registrarFunction.apply(version);
    }
}
