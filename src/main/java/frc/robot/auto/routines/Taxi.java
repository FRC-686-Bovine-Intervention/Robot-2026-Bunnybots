package frc.robot.auto.routines;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.RobotContainer;
import frc.robot.auto.AutoCommons;
import frc.robot.auto.AutoConstants.IntakeLocation;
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
		private static final Map.Entry<String, TaxiLocation> ovenTaxi = Settings.option("Oven Taxi", TaxiLocation.OVEN_TAXI);
		private static final Map.Entry<String, TaxiLocation> ovenTaxiAlt = Settings.option("Oven Taxi Alt", TaxiLocation.OVEN_TAXI_ALT);
		private static final Map.Entry<String, TaxiLocation> centerTaxi = Settings.option("Center Taxi", TaxiLocation.CENTER_TAXI);
		private static final Map.Entry<String, TaxiLocation> centerTaxiAlt = Settings.option("Center Taxi Alt", TaxiLocation.CENTER_TAXI_ALT);
		private static final Map.Entry<String, TaxiLocation> upperTaxi = Settings.option("Upper Taxi", TaxiLocation.UPPER_TAXI);
		private static final Map.Entry<String, TaxiLocation> upperTaxiAlt = Settings.option("Upper Taxi Alt", TaxiLocation.UPPER_TAXI_ALT);

		@Override
		protected Settings<TaxiLocation> generateSettings() {
			var startPosition = Taxi.startPosition.getResponse();
			if (
				startPosition == StartingPosition.OVEN_START
			) {
				return Settings.from(
                    ovenTaxiAlt,
                    ovenTaxi,
					ovenTaxiAlt
				);
			}
			else if (
				startPosition == StartingPosition.CENTER_START
			) {
				return Settings.from(
                    centerTaxiAlt,
                    centerTaxi,
					centerTaxiAlt
				);
			} else if (
				startPosition == StartingPosition.UPPER_KITCHEN
			) {
				return Settings.from(
                    upperTaxiAlt,
                    upperTaxi,
					upperTaxiAlt
				);
			} else {
				System.out.println("Returning null at first intake");
				return null;
			}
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
            AutoCommons.loadBlueChoreoTrajectory(startPosition.alias + "To" + taxiLocation.alias).getOurs(), 
            true
        );
        commands.add(firstTrajectoryCommand);

		return Commands.parallel(
			AutoCommons.setOdometryFlipped(startPosition.pose),
			Commands.sequence(commands.toArray(Command[]::new))
		);
	}
}