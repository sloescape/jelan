package riverbed.jelan.test;

import org.easymock.EasyMockSupport;
import org.junit.jupiter.api.AfterEach;

public class AbstractTests {

	protected EasyMockSupport mocks = new EasyMockSupport(); 

	@AfterEach
	void verify() {
		mocks.verifyAll();
	}
}
