package frc.robot.auto.routines;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

import choreo.trajectory.SwerveSample;
import choreo.trajectory.Trajectory;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.RobotContainer;
import frc.robot.auto.AutoCommons;
import frc.robot.auto.AutoConstants.*;
import frc.robot.auto.AutoRoutine;
import frc.robot.subsystems.drive.commands.FollowTrajectoryCommand;
import frc.util.flipping.AllianceFlipUtil;
import frc.util.flipping.AllianceFlipUtil.FieldFlipType;
import frc.util.flipping.AllianceFlipped;

public class SingleSwipe extends AutoRoutine {

    private static final AutoQuestion<StartingPosition> startPosition = new AutoQuestion<StartingPosition>("Starting Position") {
        private static final Map.Entry<String, StartingPosition> ovenStart = Settings.option("Oven Start",  StartingPosition.OVEN_START);
        private static final Map.Entry<String, StartingPosition> centerStart = Settings.option("Center Start",  StartingPosition.CENTER_START);
        private static final Map.Entry<String, StartingPosition> upperStart = Settings.option("Upper Start",  StartingPosition.UPPER_KITCHEN);

        @Override
		protected Settings<StartingPosition> generateSettings() {
			return Settings.from(ovenStart, ovenStart, centerStart, upperStart);
		}
    };

    private static final AutoQuestion<IntakeLocation> intakeLocation = new AutoQuestion<IntakeLocation>("First Intake Location") {
		private static final Map.Entry<String, IntakeLocation> carrotOne = Settings.option("Carrot One", IntakeLocation.CARROT_ONE);
		private static final Map.Entry<String, IntakeLocation> carrotTwo = Settings.option("Carrot Two", IntakeLocation.CARROT_TWO);
		private static final Map.Entry<String, IntakeLocation> carrotThree = Settings.option("Carrot Three", IntakeLocation.CARROT_THREE);
		private static final Map.Entry<String, IntakeLocation> carrotFour = Settings.option("Carrot Four", IntakeLocation.CARROT_FOUR);
		private static final Map.Entry<String, IntakeLocation> carrotFive = Settings.option("Carrot Five", IntakeLocation.CARROT_FIVE);

		@Override
		protected Settings<IntakeLocation> generateSettings() {
			var startPosition = SingleSwipe.startPosition.getResponse();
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

    private final RobotContainer robot;

    public SingleSwipe(RobotContainer robot) {
        super("Single Swipe", List.of(
            startPosition,
            intakeLocation,
            scoringLocation
        ));
        this.robot = robot;
    }

    @Override
	public Command generateCommand(DoubleSupplier autoTimer) {
		final var startPosition = SingleSwipe.startPosition.getResponse();
		final var intakeLocation = SingleSwipe.intakeLocation.getResponse();
		final var scoringLocation = SingleSwipe.scoringLocation.getResponse();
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

		return Commands.parallel(
			AutoCommons.setOdometryFlipped(startPosition.pose),
			Commands.sequence(commands.toArray(Command[]::new))
		);
	}
}