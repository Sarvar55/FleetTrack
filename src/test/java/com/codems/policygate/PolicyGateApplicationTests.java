package com.codems.policygate;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class PolicyGateApplicationTests {

	@Test
	void applicationEntryPointExists() {
		assertThat(PolicyGateApplication.class).isNotNull();
	}

}
