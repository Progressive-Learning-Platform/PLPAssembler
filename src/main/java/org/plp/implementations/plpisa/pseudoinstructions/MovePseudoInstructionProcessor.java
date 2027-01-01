package org.plp.implementations.plpisa.pseudoinstructions;

import org.plp.implementations.plpisa.PlpArgumentType;
import org.plp.implementations.plpisa.PlpCurrentAddressManager;
import org.plp.isa.AsmArgument;
import org.plp.isa.AsmArgumentType;
import org.plp.isa.AsmPseudoInstructionAssembler;

import java.util.List;

/**
 * Expands move $rd, $rs into a single addition with the zero register.
 */
public class MovePseudoInstructionProcessor implements AsmPseudoInstructionAssembler {
    private static final List<AsmArgumentType> ARGUMENT_TYPES =
            List.of(PlpArgumentType.REGISTER, PlpArgumentType.REGISTER);
    private final PlpCurrentAddressManager addressManager;

    /**
     * Creates a processor for register moves.
     *
     * @param addressManager tracks instruction addresses during preprocessing
     */
    public MovePseudoInstructionProcessor(PlpCurrentAddressManager addressManager) {
        this.addressManager = addressManager;
    }

    @Override
    public String getActualInstructions(List<AsmArgument> arguments) {
        validateArguments(arguments);
        addressManager.incrementAddressForInstruction();
        return "addu " + arguments.get(0).raw() + ", $zero, " + arguments.get(1).raw();
    }

    @Override
    public List<AsmArgumentType> getArgumentTypesOfPseudoInstruction() {
        return ARGUMENT_TYPES;
    }
}
