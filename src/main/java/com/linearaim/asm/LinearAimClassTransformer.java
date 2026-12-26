package com.linearaim.asm;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.asm.transformers.deobf.FMLDeobfuscatingRemapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * Rewrites the two vanilla inputs used by the 1.8.9 mouse look calculation:
 * <ul>
 *     <li>the sensitivity slider read is replaced with the equivalent linear value;</li>
 *     <li>the raw Y delta is scaled to the configured pitch ratio and inversion.</li>
 * </ul>
 * Class names are MCP/deobfuscated, while field names are MCP names in development and
 * SRG names in production, so both spellings are accepted.
 */
public final class LinearAimClassTransformer implements IClassTransformer {
	private static final Logger LOGGER = LogManager.getLogger("LinearAimCore");

	private static final String ENTITY_RENDERER = "net.minecraft.client.renderer.EntityRenderer";
	private static final String MOUSE_HELPER = "net/minecraft/util/MouseHelper";
	private static final String GAME_SETTINGS = "net/minecraft/client/settings/GameSettings";
	private static final String HOOKS = "com/linearaim/asm/LinearAimHooks";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass) {
		if (basicClass == null || !ENTITY_RENDERER.equals(transformedName)) {
			return basicClass;
		}

		try {
			ClassNode classNode = new ClassNode();
			new ClassReader(basicClass).accept(classNode, 0);
			boolean changed = false;

			for (MethodNode method : classNode.methods) {
				for (AbstractInsnNode instruction = method.instructions.getFirst();
						instruction != null; instruction = instruction.getNext()) {
					if (instruction.getOpcode() == Opcodes.GETFIELD) {
						FieldInsnNode field = (FieldInsnNode) instruction;
						if (isSensitivity(field)) {
							method.instructions.set(instruction, new MethodInsnNode(
									Opcodes.INVOKESTATIC, HOOKS, "getEffectiveSensitivity",
									"(Lnet/minecraft/client/settings/GameSettings;)F", false));
							changed = true;
							continue;
						}
					}

					if (instruction.getOpcode() == Opcodes.GETFIELD
							&& isMouseDeltaY((FieldInsnNode) instruction)) {
						AbstractInsnNode next = instruction.getNext();
						if (next != null && next.getOpcode() == Opcodes.I2F) {
							method.instructions.set(next, new MethodInsnNode(
									Opcodes.INVOKESTATIC, HOOKS, "scaledMouseY", "(I)F", false));
							changed = true;
						}
					}
				}
			}

			if (!changed) {
				LOGGER.error("LinearAim: expected EntityRenderer mouse look instructions were not found");
				return basicClass;
			}

			ClassWriter writer = new ClassWriter(0);
			classNode.accept(writer);
			LOGGER.info("LinearAim: applied mouse sensitivity hooks to EntityRenderer");
			return writer.toByteArray();
		} catch (Throwable throwable) {
			throw new RuntimeException("LinearAim failed to transform EntityRenderer", throwable);
		}
	}

	private static boolean isSensitivity(FieldInsnNode field) {
		return GAME_SETTINGS.equals(mappedOwner(field))
				&& "F".equals(field.desc)
				&& isFieldName(field, "mouseSensitivity", "field_74341_c");
	}

	private static boolean isMouseDeltaY(FieldInsnNode field) {
		return MOUSE_HELPER.equals(mappedOwner(field))
				&& "I".equals(field.desc)
				&& isFieldName(field, "deltaY", "field_74375_b");
	}

	private static boolean isFieldName(FieldInsnNode field, String mcpName, String srgName) {
		if (mcpName.equals(field.name) || srgName.equals(field.name)) {
			return true;
		}
		try {
			String mappedName = FMLDeobfuscatingRemapper.INSTANCE.mapFieldName(
					field.owner, field.name, field.desc);
			return mcpName.equals(mappedName) || srgName.equals(mappedName);
		} catch (Throwable ignored) {
			return false;
		}
	}

	private static String mappedOwner(FieldInsnNode field) {
		if (MOUSE_HELPER.equals(field.owner) || GAME_SETTINGS.equals(field.owner)) {
			return field.owner;
		}
		try {
			return FMLDeobfuscatingRemapper.INSTANCE.map(field.owner);
		} catch (Throwable ignored) {
			return field.owner;
		}
	}
}
