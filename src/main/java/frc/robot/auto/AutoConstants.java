package frc.robot.auto;

import static edu.wpi.first.units.Units.Seconds;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.units.measure.Time;
import frc.util.flipping.AllianceFlipped;

import frc.robot.constants.FieldConstants;

public final class AutoConstants {
	public static final Time allottedAutoTime = Seconds.of(15.3);
	public static final Time disabledTime = Seconds.of(4.0);

	public enum StartingPosition {
		UPPER_KITCHEN(FieldConstants.upperKitchenLineStartingPose, "UpperStart"),
		CENTER_START(FieldConstants.centerKitchenLineStartingPose, "CenterStart"),
		OVEN_START(FieldConstants.ovenStartingPose, "OvenStart"),
		;

		public final AllianceFlipped<Pose2d> pose;
		public final String alias;

		StartingPosition(AllianceFlipped<Pose2d> pose, String alias) {
			this.pose = pose;
			this.alias = alias;
		}
	}

	public enum IntakeLocation {
		CARROT_ONE("CarrotOne"),
		CARROT_TWO("CarrotTwo"),
		CARROT_THREE("CarrotThree"),
		CARROT_FOUR("CarrotFour"),
		CARROT_FIVE("CarrotFive");

		public final String alias;

		IntakeLocation(String alias) {
			this.alias = alias;
		}
	}

	public enum ScoringLocation {
		OVEN("Oven");

		public final String alias;

		ScoringLocation(String alias) {
			this.alias = alias;
		}
	}

	public enum TaxiLocation {
		OVEN_TAXI("OvenTaxi"),
		OVEN_TAXI_ALT("OvenTaxiAlt"),
		CENTER_TAXI("CenterTaxi"),
		CENTER_TAXI_ALT("CenterTaxiAlt"),
		UPPER_TAXI("UpperTaxi"),
		UPPER_TAXI_ALT("UpperTaxiAlt");

		public final String alias;

		TaxiLocation(String alias) {
			this.alias = alias;
		}
	}
}