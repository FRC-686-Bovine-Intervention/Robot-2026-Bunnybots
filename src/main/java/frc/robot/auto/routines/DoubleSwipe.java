package frc.robot.auto.routines;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.RobotContainer;
import frc.robot.auto.AutoCommons;
import frc.robot.auto.AutoConstants.*;
import frc.robot.auto.AutoRoutine;
import frc.robot.subsystems.drive.commands.FollowTrajectoryCommand;

public class DoubleSwipe extends AutoRoutine {

    private static final AutoQuestion<StartingPosition> startPosition = new AutoQuestion<StartingPosition>("Starting Position") {
        private static final Map.Entry<String, StartingPosition> ovenStart = Settings.option("Oven Start",  StartingPosition.OVEN_START);
        private static final Map.Entry<String, StartingPosition> centerStart = Settings.option("Center Start",  StartingPosition.CENTER_START);
        private static final Map.Entry<String, StartingPosition> upperStart = Settings.option("Upper Start",  StartingPosition.UPPER_KITCHEN);

        @Override
		protected Settings<StartingPosition> generateSettings() {
			return Settings.from(ovenStart, ovenStart, centerStart, upperStart);
		}
    };

    private static final AutoQuestion<IntakeLocation> firstIntakeLocation = new AutoQuestion<IntakeLocation>("First Intake Location") {
		private static final Map.Entry<String, IntakeLocation> carrotOne = Settings.option("Carrot One", IntakeLocation.CARROT_ONE);
		private static final Map.Entry<String, IntakeLocation> carrotTwo = Settings.option("Carrot Two", IntakeLocation.CARROT_TWO);
		private static final Map.Entry<String, IntakeLocation> carrotThree = Settings.option("Carrot Three", IntakeLocation.CARROT_THREE);
		private static final Map.Entry<String, IntakeLocation> carrotFour = Settings.option("Carrot Four", IntakeLocation.CARROT_FOUR);
		private static final Map.Entry<String, IntakeLocation> carrotFive = Settings.option("Carrot Five", IntakeLocation.CARROT_FIVE);

		@Override
		protected Settings<IntakeLocation> generateSettings() {
			var startPosition = DoubleSwipe.startPosition.getResponse();
			if (
				startPosition == StartingPosition.OVEN_START
			) {
				return Settings.from(
                    carrotFour,
                    carrotThree,
                    carrotFour,
                    carrotFive
				);
			}
			else if (
				startPosition == StartingPosition.CENTER_START
			) {
				return Settings.from(
                    carrotThree,
                    carrotTwo,
                    carrotThree,
                    carrotFour
				);
			} else if (
				startPosition == StartingPosition.UPPER_KITCHEN
			) {
				return Settings.from(
                    carrotTwo,
					carrotOne,
                    carrotTwo,
                    carrotThree
				);
			} else {
				System.out.println("Returning null at first intake");
				return null;
			}
		}
	};

    private static final AutoQuestion<IntakeLocation> secondIntakeLocation = new AutoQuestion<IntakeLocation>("Second Intake Location") {
		private static final Map.Entry<String, IntakeLocation> carrotOne = Settings.option("Carrot One", IntakeLocation.CARROT_ONE);
		private static final Map.Entry<String, IntakeLocation> carrotTwo = Settings.option("Carrot Two", IntakeLocation.CARROT_TWO);
		private static final Map.Entry<String, IntakeLocation> carrotThree = Settings.option("Carrot Three", IntakeLocation.CARROT_THREE);
		private static final Map.Entry<String, IntakeLocation> carrotFour = Settings.option("Carrot Four", IntakeLocation.CARROT_FOUR);
		private static final Map.Entry<String, IntakeLocation> carrotFive = Settings.option("Carrot Five", IntakeLocation.CARROT_FIVE);

		@Override
		protected Settings<IntakeLocation> generateSettings() {
			var startPosition = DoubleSwipe.startPosition.getResponse();
			if (
				startPosition == StartingPosition.OVEN_START
			) {
				return Settings.from(
                    carrotFive,
                    carrotThree,
                    carrotFour,
                    carrotFive
				);
			}
			else if (
				startPosition == StartingPosition.CENTER_START
			) {
				return Settings.from(
                    carrotFour,
                    carrotTwo,
                    carrotThree,
                    carrotFour
				);
			} else if (
				startPosition == StartingPosition.UPPER_KITCHEN
			) {
				return Settings.from(
                    carrotOne,
					carrotOne,
                    carrotTwo,
                    carrotThree
				);
			} else {
				System.out.println("Returning null at first intake");
				return null;
			}
		}
	};

    private static final AutoQuestion<ScoringLocation> scoringLocation = new AutoQuestion<ScoringLocation>("First Score Location") {
		private static final Map.Entry<String, ScoringLocation> oven = Settings.option("Oven", ScoringLocation.OVEN);

		@Override
		protected Settings<ScoringLocation> generateSettings() {
			return Settings.from(
                oven,
                oven
			);
		}
	};

    private static final AutoQuestion<TaxiLocation> taxiLocation = new AutoQuestion<TaxiLocation>("Taxi Location") {
        private static final Map.Entry<String, TaxiLocation> ovenTaxi = Settings.option("Oven Taxi", TaxiLocation.OVEN_TAXI);

        @Override
        protected Settings<TaxiLocation> generateSettings() {
            return Settings.from(
                ovenTaxi,
                ovenTaxi
            );
        }
    };

    private final RobotContainer robot;

    public DoubleSwipe(RobotContainer robot) {
        super("Double Swipe", List.of(
            startPosition,
            firstIntakeLocation,
            secondIntakeLocation,
            scoringLocation,
            taxiLocation
        ));
        this.robot = robot;
    }

    @Override
	public Command generateCommand(DoubleSupplier autoTimer) {
		final var startPosition = DoubleSwipe.startPosition.getResponse();
		final var intakeLocation = DoubleSwipe.firstIntakeLocation.getResponse();
		final var secondIntakeLocation = DoubleSwipe.secondIntakeLocation.getResponse();
		final var scoringLocation = DoubleSwipe.scoringLocation.getResponse();
        final var taxiLocation = DoubleSwipe.taxiLocation.getResponse();

		var commands = new ArrayList<Command>();

        var firstTrajectoryCommand = new FollowTrajectoryCommand(
            robot.drive, 
            AutoCommons.loadBlueChoreoTrajectory(startPosition.alias + "To" + intakeLocation.alias).getOurs(), 
            true
        );

        var firstCommand = Commands.deadline(
            firstTrajectoryCommand, 
            Commands.sequence(Commands.waitSeconds(0), robot.intake.intake()));
        commands.add(firstCommand);

        var secondTrajectoryCommand = new FollowTrajectoryCommand(
            robot.drive, 
            AutoCommons.loadBlueChoreoTrajectory(intakeLocation.alias + "To" + scoringLocation.alias).getOurs(), 
            false
        );

        var secondCommand = Commands.deadline(
            secondTrajectoryCommand, 
            Commands.sequence(Commands.waitSeconds(0), robot.box.eject()));
        commands.add(secondCommand);
        
        var thirdTrajectoryCommand = new FollowTrajectoryCommand(
            robot.drive, 
            AutoCommons.loadBlueChoreoTrajectory(scoringLocation.alias + "To" + secondIntakeLocation.alias).getOurs(), 
            false
        );

        var thirdCommand = Commands.deadline(
            thirdTrajectoryCommand, 
            Commands.sequence(Commands.waitSeconds(0), robot.intake.intake()));
        commands.add(thirdCommand);

        var fourthTrajectoryCommand = new FollowTrajectoryCommand(
            robot.drive, 
            AutoCommons.loadBlueChoreoTrajectory(secondIntakeLocation.alias + "To" + scoringLocation.alias).getOurs(), 
            false
        );

        var fourthCommand = Commands.deadline(
            fourthTrajectoryCommand, 
            Commands.sequence(Commands.waitSeconds(0), robot.box.eject()));
        commands.add(fourthCommand);

        var fifthTrajectoryCommand = new FollowTrajectoryCommand(
            robot.drive, 
            AutoCommons.loadBlueChoreoTrajectory(scoringLocation.alias + "To" + taxiLocation.alias).getOurs(), 
            false
        );
        commands.add(fifthTrajectoryCommand);

		return Commands.parallel(
			AutoCommons.setOdometryFlipped(startPosition.pose),
			Commands.sequence(commands.toArray(Command[]::new))
		);
	}
}