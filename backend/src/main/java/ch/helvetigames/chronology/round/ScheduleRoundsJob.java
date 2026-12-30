package ch.helvetigames.chronology.round;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("schedule-rounds")
class ScheduleRoundsJob implements ApplicationRunner {

	private final RoundScheduler roundScheduler;

	ScheduleRoundsJob(RoundScheduler roundScheduler) {
		this.roundScheduler = roundScheduler;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		roundScheduler.scheduleUpcoming();
	}

}
