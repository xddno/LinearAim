package com.linearaim.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsStoreTest {
	@TempDir
	Path tempDir;

	@Test
	void createsDefaultConfigAndPersistsChanges() throws IOException {
		Path config = tempDir.resolve("linearaim.json");
		RecordingLog log = new RecordingLog();
		LinearAimSettings settings = new SettingsStore(config, () -> 0.5D, log).load();

		assertEquals(2, settings.configVersion);
		assertEquals(6.82D, settings.sensitivity, 1.0E-9D);
		assertTrue(Files.exists(config));

		settings.sensitivity = 6.25D;
		settings.save();

		LinearAimSettings reloaded = new SettingsStore(config, () -> Double.NaN, log).load();
		assertEquals(6.25D, reloaded.getSensitivity(), 1.0E-9D);
		assertEquals(2, reloaded.configVersion);
	}

	@Test
	void migratesOldConfigAndKeepsBackup() throws IOException {
		Path config = tempDir.resolve("linearaim.json");
		String json = "{\n"
				+ "  \"configVersion\": 1,\n"
				+ "  \"enabled\": true,\n"
				+ "  \"sensitivity\": 6.25,\n"
				+ "  \"verticalSensitivity\": 1.5,\n"
				+ "  \"mYaw\": 0.022,\n"
				+ "  \"mPitch\": 0.022,\n"
				+ "  \"invertY\": false\n"
				+ "}";
		Files.write(config, json.getBytes(StandardCharsets.UTF_8));

		RecordingLog log = new RecordingLog();
		LinearAimSettings settings = new SettingsStore(config, () -> 0.5D, log).load();

		assertEquals(2, settings.configVersion);
		assertEquals(6.82D, settings.getSensitivity(), 1.0E-9D);
		assertEquals(1.5D, settings.getSensitivityYScale(), 1.0E-9D);
		assertTrue(Files.exists(tempDir.resolve("linearaim.json.v1.bak")));
		assertTrue(log.messages.stream().anyMatch(message -> message.contains("旧版配置")));
	}

	@Test
	void fallsBackToDefaultsForInvalidConfig() throws IOException {
		Path config = tempDir.resolve("linearaim.json");
		Files.write(config, "not-json".getBytes(StandardCharsets.UTF_8));

		RecordingLog log = new RecordingLog();
		LinearAimSettings settings = new SettingsStore(config, () -> 0.5D, log).load();

		assertEquals(6.82D, settings.getSensitivity(), 1.0E-9D);
		assertFalse(log.messages.isEmpty());
	}

	private static final class RecordingLog implements SettingsLog {
		private final List<String> messages = new ArrayList<>();

		@Override
		public void info(String message) {
			messages.add(message);
		}

		@Override
		public void warn(String message, Throwable error) {
			messages.add(message);
		}

		@Override
		public void error(String message, Throwable error) {
			messages.add(message);
		}
	}
}
