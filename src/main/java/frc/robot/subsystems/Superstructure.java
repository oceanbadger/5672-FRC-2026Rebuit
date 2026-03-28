package frc.robot.subsystems;

import java.util.function.Supplier;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.math.geometry.Translation3d;

import static edu.wpi.first.units.Units.Degrees;
import static edu.wpi.first.units.Units.Meter;
import static edu.wpi.first.units.Units.RPM;

import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.LinearVelocity;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.button.Trigger;

import frc.robot.Constants;

public class Superstructure extends SubsystemBase {

  // -----------------------------
  // Subsystems
  // -----------------------------
  public final ShooterSubsystem shooter;
  public final TurretSubsystem turret;
  public final HoodSubsystem hood;
  public final Intake intake;
  public final HopperSubsystem hopper;
  public final KickerSubsystem kicker;
  public final PivotSubsystem pivot;

  // -----------------------------
  // Internal state
  // -----------------------------
  private static final AngularVelocity SHOOTER_TOLERANCE = RPM.of(100);
  private static final Angle TURRET_TOLERANCE = Degrees.of(1);
  private static final Angle HOOD_TOLERANCE = Degrees.of(2);

  private final Trigger isShooterAtSpeed;
  private final Trigger isTurretOnTarget;
  private final Trigger isHoodOnTarget;
  private final Trigger isReadyToShoot;

  private AngularVelocity targetShooterSpeed = RPM.of(0);
  private Angle targetTurretAngle = Degrees.of(0);
  private Angle targetHoodAngle = Degrees.of(0);

  private Translation3d aimPoint = Constants.AimPoints.RED_HUB.value;

  // -----------------------------
  // Constructor
  // -----------------------------
  public Superstructure(
      ShooterSubsystem shooter,
      TurretSubsystem turret,
      HoodSubsystem hood,
      Intake intake,
      HopperSubsystem hopper,
      KickerSubsystem kicker,
      PivotSubsystem pivot) {

    this.shooter = shooter;
    this.turret = turret;
    this.hood = hood;
    this.intake = intake;
    this.hopper = hopper;
    this.kicker = kicker;
    this.pivot = pivot;

    // Triggers
    this.isShooterAtSpeed = new Trigger(
        () -> Math.abs(shooter.getSpeed().in(RPM) - 
                       targetShooterSpeed.in(RPM)) < SHOOTER_TOLERANCE.in(RPM));

    this.isTurretOnTarget = new Trigger(
        () -> Math.abs(turret.getRawAngle().in(Degrees) -
                       targetTurretAngle.in(Degrees)) < TURRET_TOLERANCE.in(Degrees));

    this.isHoodOnTarget = new Trigger(
        () -> Math.abs(hood.getAngle().in(Degrees) -
                       targetHoodAngle.in(Degrees)) < HOOD_TOLERANCE.in(Degrees));

    this.isReadyToShoot =
        isShooterAtSpeed.and(isTurretOnTarget).and(isHoodOnTarget);
  }

  // -----------------------------
  // STOP EVERYTHING
  // -----------------------------
  public Command stopAllCommand() {
    return Commands.parallel(
        shooter.stop().asProxy(),
        turret.set(0).asProxy(),
        hood.set(0).asProxy(),
        intake.intakeOff().asProxy(),
        hopper.stopCommand().asProxy(),
        kicker.stopCommand().asProxy()
    ).withName("Superstructure.stopAll");
  }

  // -----------------------------
  // AIMING
  // -----------------------------
  public Command aimCommand(AngularVelocity shooterSpeed, Angle turretAngle, Angle hoodAngle) {
    return Commands.runOnce(() -> {
      targetShooterSpeed = shooterSpeed;
      targetTurretAngle = turretAngle;
      targetHoodAngle = hoodAngle;
    }).andThen(
        Commands.parallel(
            turret.setAngle(turretAngle).asProxy(),
            hood.setAngle(hoodAngle).asProxy()
        )
    ).withName("Superstructure.aim");
  }

  public Command aimDynamicCommand(
      Supplier<AngularVelocity> shooterSpeedSupplier,
      Supplier<Angle> turretAngleSupplier,
      Supplier<Angle> hoodAngleSupplier) {

    return Commands.parallel(
        shooter.setSpeedDynamic(shooterSpeedSupplier).asProxy(),
        turret.setAngleDynamic(turretAngleSupplier).asProxy(),
        hood.setAngleDynamic(hoodAngleSupplier).asProxy()
    ).withName("Superstructure.aimDynamic");
  }

  public Command waitUntilReadyCommand() {
    return Commands.waitUntil(isReadyToShoot)
        .withName("Superstructure.waitUntilReady");
  }

  public Command aimAndWaitCommand(AngularVelocity shooterSpeed, Angle turretAngle, Angle hoodAngle) {
    return aimDynamicCommand(() -> shooterSpeed, () -> turretAngle, () -> hoodAngle)
        .andThen(waitUntilReadyCommand())
        .withName("Superstructure.aimAndWait");
  }

  // -----------------------------
  // TURRET SHORTCUTS
  // -----------------------------
  public Command setTurretForward() {
    return turret.setAngle(Degrees.of(0))
        .withName("Superstructure.setTurretForward");
  }

  public Command setTurretLeft() {
    return turret.setAngle(Degrees.of(45))
        .withName("Superstructure.setTurretLeft");
  }

  public Command setTurretRight() {
    return turret.setAngle(Degrees.of(-45))
        .withName("Superstructure.setTurretRight");
  }

  // -----------------------------
  // HOPPER + KICKER
  // -----------------------------
  public Command hopperFeedCommand() {
    return hopper.feedCommand().withName("Superstructure.hopperFeed");
  }

  public Command hopperReverseCommand() {
    return hopper.reverseCommand().withName("Superstructure.hopperReverse");
  }

  public Command kickerFeedCommand() {
    return kicker.feedCommand().withName("Superstructure.kickerFeed");
  }

  public Command kickerStopCommand() {
    return kicker.stopCommand().withName("Superstructure.kickerStop");
  }

  public Command feedAllCommand() {
    return Commands.parallel(
        hopper.feedCommand().asProxy(),
        kicker.feedCommand().asProxy(),
        intake.intakeOn().asProxy()
    ).withName("Superstructure.feedAll");
  }

  public Command backFeedAllCommand() {
    return Commands.parallel(
        hopper.backFeedCommand().asProxy(),
        intake.intakeReverseCommand().asProxy(),
        kicker.stopCommand().asProxy()
    ).withName("Superstructure.backFeedAll");
  }

  public Command stopFeedingAllCommand() {
    return Commands.parallel(
        hopper.stopCommand().asProxy(),
        kicker.stopCommand().asProxy(),
        intake.intakeOff().asProxy()
    ).withName("Superstructure.stopFeedingAll");
  }

  // -----------------------------
  // INTAKE COMMANDS
  // -----------------------------
  public Command intakeCommand() {
    return intake.intakeOn().withName("Superstructure.intake");
  }

  public Command intakeOffCommand() {
    return intake.intakeOff().withName("Superstructure.intakeOff");
  }

  public Command intakeReverseCommand() {
    return Commands.run(() -> intake.driveFeedOut())
        .withName("Superstructure.intakeReverse");
  }

  public Command pivotUpCommand() {
    return Commands.run(() -> pivot.goUpper());
  }

  public Command pivotDownCommand() {
    return Commands.run(() -> pivot.goLower());
  }

  // -----------------------------
  // SHOOTER COMMANDS
  // -----------------------------
  public Command shootCommand() {
    return shooter.spinUp().withName("Superstructure.shoot");
  }

  public Command stopShootingCommand() {
    return shooter.stop().withName("Superstructure.stopShooting");
  }

  // -----------------------------
  // REZERO
  // -----------------------------
  public Command rezeroIntakePivotAndTurretCommand() {
    return Commands.parallel(
        turret.rezero().withName("Superstructure.rezeroTurret")
    ).withName("Superstructure.rezeroAll");
  }

  // -----------------------------
  // AIM POINT / SHOOTER POSE
  // -----------------------------
  public Pose3d getShooterPose() {
    return new Pose3d(
        new Translation3d(
            Meter.of(-0.3),
            Meter.of(0),
            Meter.of(0.6)),
        getAimRotation3d());
  }

  public Rotation3d getAimRotation3d() {
    return new Rotation3d(
        Degrees.of(0),
        hood.getAngle().unaryMinus(),
        turret.getRobotAdjustedAngle());
  }

  public Translation3d getAimPoint() {
    return aimPoint;
  }

  public void setAimPoint(Translation3d newPoint) {
    aimPoint = newPoint;
  }

  public LinearVelocity getTangentialVelocity() {
    return shooter.getTangentialVelocity();
  }
}