package frc.robot.subsystems;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.MotorType;

import edu.wpi.first.math.MathUtil;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import frc.robot.constants.DeviceIDs;
import frc.robot.constants.IntakeConstants;

public class Intake extends SubsystemBase {

    private final SparkFlex intakeMotor;

    public Intake() {
        intakeMotor = new SparkFlex(DeviceIDs.INTAKE, MotorType.kBrushless);

        intakeMotor.configure(
            IntakeConstants.intakeConfig,
            ResetMode.kResetSafeParameters,
            PersistMode.kPersistParameters
        );
    }

    // -------------------------
    // BASIC MOTOR CONTROL
    // -------------------------

    /** Run intake at full forward speed */
    public void driveFeedIn() {
        intakeMotor.set(-0.95);
    }

    /** Run intake in reverse */
    public void driveFeedOut() {
        intakeMotor.set(1.0);
    }

    /** Stop intake */
    public void stopFeed() {
        intakeMotor.set(0.0);
    }

    // -------------------------
    // TELEOP VARIABLE SPEED (if needed)
    // -------------------------
    public void driveFeedInTele(double stick) {
        double power = MathUtil.clamp(Math.pow(stick, 2), 0, 0.9);
        intakeMotor.set(-power);
    }

    // -------------------------
    // COMMANDS
    // -------------------------

    /** Command: Intake forward */
    public Command intakeOn() {
        return run(() -> driveFeedIn())
                .withName("Intake.forward");
    }

    /** Command: Intake stop */
    public Command intakeOff() {
        return runOnce(() -> stopFeed())
                .withName("Intake.stop");
    }

    /** Command: Intake reverse */
    public Command intakeReverseCommand() {
        return run(() -> driveFeedOut())
                .withName("Intake.reverse");
    }

    // -------------------------
    // STATUS
    // -------------------------
    public double getIntakeOutput() {
        return intakeMotor.getAppliedOutput();
    }
}