package frc.robot.auto.routines;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.RobotContainer;
import frc.robot.auto.AutoCommons;
import frc.robot.auto.AutoConstants.StartingPosition;
import frc.robot.auto.AutoConstants.TaxiLocation;
import frc.robot.auto.AutoRoutine;
import frc.robot.subsystems.drive.commands.FollowTrajectoryCommand;

public class Taxi extends AutoRoutine {
	private static final AutoQuestion<StartingPosition> startPosition = new AutoQuestion<StartingPosition>("Starting Position") {
		private static final Map.Entry<String, StartingPosition> ovenStart = Settings.option("Oven Start",  StartingPosition.OVEN_START);
		private static final Map.Entry<String, StartingPosition> centerStart = Settings.option("Center Start",  StartingPosition.CENTER_START);
		private static final Map.Entry<String, StartingPosition> upperStart = Settings.option("Upper Start",  StartingPosition.UPPER_KITCHEN);

		@Override
		protected Settings<StartingPosition> generateSettings() {
			return Settings.from(ovenStart, ovenStart, centerStart, upperStart);
		}
	};

	private static final AutoQuestion<TaxiLocation> taxiLocation = new AutoQuestion<TaxiLocation>("Taxi Location") {
		private static final Map.Entry<String, TaxiLocation> taxi = Settings.option("Forward Taxi", TaxiLocation.TAXI);
		private static final Map.Entry<String, TaxiLocation> taxiAlt = Settings.option("Alternative Taxi", TaxiLocation.TAXI_ALT);

		@Override
		protected Settings<TaxiLocation> generateSettings() {
			return Settings.from(taxi, taxi, taxiAlt);
		}
	};

	private final RobotContainer robot;

	public Taxi(RobotContainer robot) {
		super("Taxi", List.of(
			startPosition,
			taxiLocation
		));
		this.robot = robot;
	}

	@Override
	public Command generateCommand(DoubleSupplier autoTimer) {
		final var startPosition = Taxi.startPosition.getResponse();
		final var taxiLocation = Taxi.taxiLocation.getResponse();
		var commands = new ArrayList<Command>();

		var firstTrajectoryCommand = new FollowTrajectoryCommand(
			robot.drive,
			AutoCommons.loadBlueChoreoTrajectory(startPosition.alias + taxiLocation.alias).getOurs(),
			true
		);
		commands.add(firstTrajectoryCommand);

		return Commands.parallel(
			AutoCommons.setOdometryFlipped(startPosition.pose),
			Commands.sequence(commands.toArray(Command[]::new))
		);
	}
}
