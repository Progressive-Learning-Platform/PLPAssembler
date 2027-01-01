package org.plp.implementations.plpisa;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.plp.implementations.plpisa.argument.PlpNumericLiteralArgument;
import org.plp.implementations.plpisa.argument.PlpRegisterArgument;
import org.plp.implementations.plpisa.instructions.RTypeInstructionsProcessor;
import org.plp.implementations.plpisa.pseudoinstructions.PlpPseudoInstructionsPerformer;
import org.plp.isa.AsmArgument;
import org.plp.isa.AsmToken;
import org.plp.isa.exceptions.AsmAssemblerException;

import java.util.List;
import java.util.stream.Collectors;

public class MovePseudoInstructionTest {
    @Test
    void testMoveExpandsToOneEncodableInstruction() {
        PlpCurrentAddressManager address = new PlpCurrentAddressManager(100L);
        PlpPseudoInstructionsPerformer performer = new PlpPseudoInstructionsPerformer(address);
        String expanded = performer.perform("move", List.of(
                new PlpRegisterArgument("$t0"), new PlpRegisterArgument("$t1")));

        Assertions.assertEquals("addu $t0, $zero, $t1", expanded);
        Assertions.assertEquals(104L, address.getCurrentAddress());

        // The assembler resets the address before encoding the expanded instruction.
        address.setCurrentAddress(100L);
        List<AsmToken> tokens = new PlpLexer().lex(expanded);
        PlpArgumentProcessor processor = new PlpArgumentProcessor(new PlpSymbolTable());
        List<AsmArgument> operands = tokens.stream().skip(1)
                .filter(token -> token.getTokenType() != PlpTokenType.COMMA)
                .map(processor::getArgument)
                .collect(Collectors.toList());
        RTypeInstructionsProcessor addu = new RTypeInstructionsProcessor("addu", 0x21, address);
        Assertions.assertEquals(0x00094021L, addu.assemble(operands));
        Assertions.assertEquals(104L, address.getCurrentAddress());
    }

    @Test
    void testInvalidMoveDoesNotAdvanceAddress() {
        PlpCurrentAddressManager address = new PlpCurrentAddressManager(100L);
        PlpPseudoInstructionsPerformer performer = new PlpPseudoInstructionsPerformer(address);
        AsmArgument register = new PlpRegisterArgument("$t0");
        AsmArgument number = new PlpNumericLiteralArgument("1");

        Assertions.assertThrows(AsmAssemblerException.class, () -> performer.perform("move", List.of(register)));
        Assertions.assertThrows(AsmAssemblerException.class, () -> performer.perform("move", List.of(number, register)));
        Assertions.assertThrows(AsmAssemblerException.class, () -> performer.perform("move", List.of(register, number)));
        Assertions.assertEquals(100L, address.getCurrentAddress());
    }
}
