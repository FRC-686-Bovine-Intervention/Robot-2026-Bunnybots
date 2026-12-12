package frc.robot.subsystems.box;

import edu.wpi.first.wpilibj.DigitalInput;

public class BoxSensorsIORio implements BoxSensorsIO{
    private final DigitalInput ejectSensor;
    private final DigitalInput stageSensor;

    @Override
    public void updateInputs(BoxSensorsIOInputs inputs) {
        inputs.ejectSensor = ejectSensor.get();
        inputs.stageSensor = stageSensor.get();
    }
    public BoxSensorsIORio() {
        ejectSensor = new DigitalInput(0);
        stageSensor = new DigitalInput(1);
    }
}

