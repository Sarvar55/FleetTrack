package com.codems.fleettrack;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class FleetTrackApplicationTests {

	@Test
	void applicationEntryPointExists() {
		assertThat(FleetTrackApplication.class).isNotNull();
	}

}
