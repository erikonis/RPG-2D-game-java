package rpg.browser;

import org.teavm.model.BasicBlock;
import org.teavm.model.ClassHolder;
import org.teavm.model.ClassHolderTransformer;
import org.teavm.model.ClassHolderTransformerContext;
import org.teavm.model.Instruction;
import org.teavm.model.MethodDescriptor;
import org.teavm.model.MethodHolder;
import org.teavm.model.instructions.IntegerConstantInstruction;
import org.teavm.model.instructions.PutFieldInstruction;

/**
 * Corrects the class java.awt.Color of TeaVM while it is compiled. In Java, new Color(0xFF0000) is an opaque red.
 * There it is an invisible one, because the highest byte is read as the opacity.
 */
public final class OpaqueColours implements ClassHolderTransformer {
    @Override
    public void transformClass(ClassHolder type, ClassHolderTransformerContext context) {
        if (!type.getName().equals("java.awt.Color")) return;
        MethodHolder constructor = type.getMethod(new MethodDescriptor("<init>", int.class, void.class));
        for (BasicBlock block : constructor.getProgram().getBasicBlocks()) {
            for (Instruction instruction : block) {
                if (!(instruction instanceof PutFieldInstruction put) || !put.getField().getFieldName().equals("a")) continue;
                IntegerConstantInstruction opaque = new IntegerConstantInstruction();
                opaque.setConstant(255);
                opaque.setReceiver(constructor.getProgram().createVariable());
                put.insertPrevious(opaque);
                put.setValue(opaque.getReceiver());
            }
        }
    }
}
