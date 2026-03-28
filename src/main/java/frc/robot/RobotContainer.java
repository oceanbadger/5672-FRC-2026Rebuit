package frc.robot;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.Trigger;

import frc.robot.controls.DriverControls;
import frc.robot.controls.OperatorControls;
import frc.robot.controls.PoseControls;
import frc.robot.Constants.ControllerConstants;

import frc.robot.subsystems.HoodSubsystem;
import frc.robot.subsystems.HopperSubsystem;
import frc.robot.subsystems.KickerSubsystem;
import frc.robot.subsystems.PivotSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.Superstructure;
import frc.robot.subsystems.SwerveDrivetrain;
import frc.robot.subsystems.TurretSubsystem;
import frc.robot.subsystems.Intake;

public class RobotContainer {

  // -----------------------------
  // Subsystems
  // -----------------------------
  private final SwerveDrivetrain drivebase = new SwerveDrivetrain();

  private final TurretSubsystem turret = new TurretSubsystem();
  private final ShooterSubsystem shooter = new ShooterSubsystem();
  private final HopperSubsystem hopper = new HopperSubsystem();
  private final KickerSubsystem kicker = new KickerSubsystem();
  private final HoodSubsystem hood = new HoodSubsystem();
  private final PivotSubsystem pivot = new PivotSubsystem();
  private final Intake intake = new Intake();     // <--- INTAKE ADDED

  private final Superstructure superstructure =
      new Superstructure(shooter, turret, hood, intake, hopper, kicker, pivot);

  private final SendableChooser<Command> autoChooser;

  private Alliance currentAlliance = Alliance.Red;

  public RobotContainer() {

    configureBindings();
    buildNamedAutoCommands();

    onAllianceChanged(getAlliance());
    new Trigger(() -> getAlliance() != currentAlliance)
      .onTrue(Commands.runOnce(() -> onAllianceChanged(getAlliance()))
      .ignoringDisable(true));

    autoChooser = AutoBuilder.buildAutoChooser();
    autoChooser.setDefaultOption("Do Nothing", Commands.none());

    SmartDashboard.putData("Auto Chooser", autoChooser);
  }

  // -----------------------------
  // Controller Bindings
  // -----------------------------
  private void configureBindings() {

    DriverControls.configure(
        ControllerConstants.kDriverControllerPort,
        drivebase,
        superstructure);

    OperatorControls.configure(
        ControllerConstants.kOperatorControllerPort,
        superstructure);

    PoseControls.configure(
        ControllerConstants.kPoseControllerPort,
        drivebase);
  }

  private void buildNamedAutoCommands() {

    NamedCommands.registerCommand("ScoreCoral",
        Commands.runOnce(() -> System.out.println("Scoring Coral!")));

    NamedCommands.registerCommand("Dealgae",
        Commands.runOnce(() -> System.out.println("Dealgae!")));
  }

  public Command getAutonomousCommand() {
    return autoChooser.getSelected();
  }

  public Pose2d getRobotPose() {
    return drivebase.getPose();
  }

  public Pose3d getAimDirection() {
    Pose3d shooterPose = superstructure.getShooterPose();
    Pose3d robotPose3d = new Pose3d(drivebase.getPose());

    return robotPose3d.plus(
        new Transform3d(
            shooterPose.getTranslation(),
            shooterPose.getRotation()));
  }

  private Alliance getAlliance() {
    return DriverStation.getAlliance().orElse(Alliance.Red);
  }

  private void onAllianceChanged(Alliance alliance) {
    currentAlliance = alliance;

    if (alliance == Alliance.Blue) {
      superstructure.setAimPoint(Constants.AimPoints.BLUE_HUB.value);
    } else {
      superstructure.setAimPoint(Constants.AimPoints.RED_HUB.value);
    }
  }
}

 ////

/* [COMMENTED]
//Robot Container 2 
package frc.robot;

import java.io.File;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;

import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.Trigger;

import frc.robot.Constants.ControllerConstants;
import frc.robot.controls.DriverControls;
import frc.robot.controls.OperatorControls;
import frc.robot.controls.PoseControls;

import frc.robot.subsystems.HoodSubsystem;
import frc.robot.subsystems.HopperSubsystem;
import frc.robot.subsystems.KickerSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.Superstructure;
import frc.robot.subsystems.SwerveDrivetrain;
import frc.robot.subsystems.TurretSubsystem;

public class RobotContainer {

  // -----------------------------
  // REAL SUBSYSTEMS
  // -----------------------------
  private final SwerveDrivetrain drivebase = new SwerveDrivetrain();

  private final TurretSubsystem turret = new TurretSubsystem();
  private final ShooterSubsystem shooter = new ShooterSubsystem();
  private final HopperSubsystem hopper = new HopperSubsystem();
  private final KickerSubsystem kicker = new KickerSubsystem();
  private final HoodSubsystem hood = new HoodSubsystem();

  // Superstructure NO LONGER includes intake
  private final Superstructure superstructure =
      new Superstructure(shooter, turret, hood, hopper, kicker);

  private final SendableChooser<Command> autoChooser;

  private Alliance currentAlliance = Alliance.Red;

  // -----------------------------
  // CONSTRUCTOR
  // -----------------------------
  public RobotContainer() {

    // Set up controls
    configureBindings();
    buildNamedAutoCommands();

    // Alliance handling
    onAllianceChanged(getAlliance());
    new Trigger(() -> getAlliance() != currentAlliance)
        .onTrue(Commands.runOnce(() -> onAllianceChanged(getAlliance())).ignoringDisable(true));

    // AutoChooser
    autoChooser = AutoBuilder.buildAutoChooser();
    autoChooser.setDefaultOption("Do Nothing", Commands.none());
    autoChooser.addOption("Drive Forward", drivebase.driveCommand(
        () -> 0.5,
        () -> 0,
        () -> 0).withTimeout(2));

    SmartDashboard.putData("Auto Chooser", autoChooser);
  }

  // -----------------------------
  // CONTROLLER BINDINGS
  // -----------------------------
  private void configureBindings() {
    System.out.println("ROBOT CONTAINER: Binding controls.");

    DriverControls.configure(
        ControllerConstants.kDriverControllerPort,
        drivebase,
        superstructure);

    OperatorControls.configure(
        ControllerConstants.kOperatorControllerPort,
        drivebase,
        superstructure);

    PoseControls.configure(
        ControllerConstants.kPoseControllerPort,
        drivebase);
  }

  // -----------------------------
  // PathPlanner Named Commands
  // -----------------------------
  private void buildNamedAutoCommands() {

    NamedCommands.registerCommand("ScoreCoral",
        Commands.runOnce(() -> System.out.println("Scoring Coral!")));

    NamedCommands.registerCommand("Dealgae",
        Commands.runOnce(() -> System.out.println("Dealgae!")));

    NamedCommands.registerCommand("driveForwards",
        drivebase.driveCommand(() -> 0.5, () -> 0, () -> 0).withTimeout(2));
  }

  // -----------------------------
  // AUTO SELECTION
  // -----------------------------
  public Command getAutonomousCommand() {
    return autoChooser.getSelected();
  }

  // -----------------------------
  // POSE / AIM ACCESS
  // -----------------------------
  public Pose2d getRobotPose() {
    return drivebase.getPose();
  }

  public Pose3d getAimDirection() {
    Pose3d shooterPose = superstructure.getShooterPose();
    return drivebase.getPose().plus(new Transform3d(
        shooterPose.getTranslation(), shooterPose.getRotation()));
  }

  public Translation3d getAimPoint() {
    return superstructure.getAimPoint();
  }

  public void setAimPoint(Translation3d p) {
    superstructure.setAimPoint(p);
  }

  // -----------------------------
  // ALLIANCE + FIELD ZONES
  // -----------------------------
  private Alliance getAlliance() {
    return DriverStation.getAlliance().orElse(Alliance.Red);
  }

  private void onAllianceChanged(Alliance alliance) {
    currentAlliance = alliance;

    if (alliance == Alliance.Blue) {
      superstructure.setAimPoint(Constants.AimPoints.BLUE_HUB.value);
    } else {
      superstructure.setAimPoint(Constants.AimPoints.RED_HUB.value);
    }

    System.out.println("Alliance changed to: " + alliance);
  }
}
``
*/


/* //Remove line to uncomment
 package frc.robot;

import java.io.File;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.auto.NamedCommands;

import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Transform3d;
import edu.wpi.first.math.geometry.Translation3d;
import static edu.wpi.first.units.Units.Inches;
import edu.wpi.first.units.measure.Distance;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.Filesystem;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import edu.wpi.first.wpilibj2.command.button.Trigger;
import frc.robot.Constants.ControllerConstants;
//import frc.robot.controls.DriverControls;
import frc.robot.controls.OperatorControls;
//import frc.robot.controls.PoseControls;
import frc.robot.subsystems.HoodSubsystem;
import frc.robot.subsystems.HopperSubsystem;
import frc.robot.subsystems.Intake;
import frc.robot.subsystems.KickerSubsystem;
import frc.robot.subsystems.PivotSubsystem;
import frc.robot.subsystems.ShooterSubsystem;
import frc.robot.subsystems.Superstructure;
// import frc.robot.subsystems.SwerveSubsystem;
import frc.robot.subsystems.TurretSubsystem;
//import swervelib.SwerveDrive;

import frc.robot.subsystems.SwerveDrivetrain;
import frc.robot.commands.FieldCentricDrive;
import frc.robot.commands.IntakeCommand;

public class RobotContainer {
  public static final SwerveDrivetrain drive = new SwerveDrivetrain();
  private final TurretSubsystem turret = new TurretSubsystem();
  private final ShooterSubsystem shooter = new ShooterSubsystem();
   public static final Intake intake = new Intake();
    public static final PivotSubsystem pivot = new PivotSubsystem(); 
     private final HopperSubsystem hopper = new HopperSubsystem();
  private final KickerSubsystem kicker = new KickerSubsystem();
  private final HoodSubsystem hood = new HoodSubsystem();

  private final CommandXboxController controller0 = new CommandXboxController(0);
  private final CommandXboxController controller1 = new CommandXboxController(1);



  private final Superstructure superstructure = new Superstructure(shooter, turret, hood, hopper, kicker);

  private final SendableChooser<Command> autoChooser;

  // Track current alliance for change detection
  private Alliance currentAlliance = Alliance.Red;
 */
  /**
   * The container for the robot. Contains subsystems, I/O devices, and commands.
   */
  // [COMMENTED] public RobotContainer() {
    // Configure the trigger bindings
    // [COMMENTED] configureBindings();
    // [COMMENTED] buildNamedAutoCommands();

    // Initialize alliance (default to red if not present)
    // [COMMENTED] onAllianceChanged(getAlliance());

    // Set up trigger to detect alliance changes
    // [COMMENTED] new Trigger(() -> getAlliance() != currentAlliance)
        // [COMMENTED] .onTrue(Commands.runOnce(() -> onAllianceChanged(getAlliance())).ignoringDisable(true));

    // Triggers for auto aim/pass poses
    // new Trigger(() -> isInAllianceZone())
    //     .onChange(Commands.runOnce(() -> onZoneChanged()).ignoringDisable(true));

    // new Trigger(() -> isOnAllianceOutpostSide())
    //     .onChange(Commands.runOnce(() -> onZoneChanged()).ignoringDisable(true));

    // [COMMENTED] if (!Robot.isReal() || true) {
      // [COMMENTED] DriverStation.silenceJoystickConnectionWarning(true);
    // [COMMENTED] }

    // Have the autoChooser pull in all PathPlanner autos as options
    // [COMMENTED] autoChooser = AutoBuilder.buildAutoChooser();

    // Set the default auto (do nothing)
    // [COMMENTED] autoChooser.setDefaultOption("Do Nothing", Commands.none());

    // Add a simple auto option to have the robot drive forward for 1 second then
    // stop
    //autoChooser.addOption("Drive Forward", drive.driveForward().withTimeout(10));

    // Put the autoChooser on the SmartDashboard
    // [COMMENTED] SmartDashboard.putData("Auto Chooser", autoChooser);
  // [COMMENTED] }

  // [COMMENTED] private void configureBindings() {
    // Set up controllers
    //DriverControls.configure(ControllerConstants.kDriverControllerPort, drivebase, superstructure);
    // [COMMENTED] OperatorControls.configure(ControllerConstants.kOperatorControllerPort, superstructure);
   // PoseControls.configure(ControllerConstants.kPoseControllerPort, drivebase);
  // [COMMENTED] }

  // [COMMENTED] private void buildNamedAutoCommands() {
    // Add any auto commands to the NamedCommands here

// this is where the autos go i just commented all of these little commands out because they were being
//  fed from the og drive subsystem which was commented out

    // NamedCommands.registerCommand("ScoreCoral",
    //     Commands.runOnce(() -> System.out.println("Scoring Coral!"), drivebase)
    //         .andThen(Commands.waitSeconds(1))
    //         .withName("Auto.ScoreCoral"));

    // NamedCommands.registerCommand("Dealgae",
    //     Commands.runOnce(() -> System.out.println("Dealgae!"), drivebase)
    //         .andThen(Commands.waitSeconds(1))
    //         .withName("Auto.Dealgae"));

    // NamedCommands.registerCommand("driveBackwards",
    //     drivebase.driveBackwards().withTimeout(1)
    //         .withName("Auto.driveBackwards"));

    // NamedCommands.registerCommand("driveForwards",
    //     drivebase.driveForward().withTimeout(2)
    //         .withName("Auto.driveForwards"));
  // [COMMENTED] }

  // [COMMENTED] public Command getAutonomousCommand() {
    // [COMMENTED] return autoChooser.getSelected();
  // [COMMENTED] }

  // public SwerveDrive getSwerveDrive() {
  //   return drive.getSwerveDrive();
  // }

  // [COMMENTED] public Pose2d getRobotPose() {
    // [COMMENTED] return drive.getPose();
  // [COMMENTED] }

  // public Pose3d getAimDirection() {
  //   // Apply robot heading first, then turret/hood rotation on top
  //   Pose3d shooterPose = superstructure.getShooterPose();

  //   var pose = drive.getPose3d().plus(new Transform3d(
  //       shooterPose.getTranslation(), shooterPose.getRotation()));

  //   return pose;
  // }

  // [COMMENTED] public Translation3d getAimPoint() {
    // [COMMENTED] return superstructure.getAimPoint();
  // [COMMENTED] }

  // [COMMENTED] public void setAimPoint(Translation3d aimPoint) {
    // [COMMENTED] superstructure.setAimPoint(aimPoint);
  // [COMMENTED] }

  // [COMMENTED] private Alliance getAlliance() {
    // [COMMENTED] return DriverStation.getAlliance().orElse(Alliance.Red);
  // [COMMENTED]}

  // private boolean isInAllianceZone() {
  //   Alliance alliance = getAlliance();
  //   Distance blueZone = Inches.of(182);
  //   Distance redZone = Inches.of(469);

  //   if (alliance == Alliance.Blue && drivebase.getPose().getMeasureX().lt(blueZone)) {
  //     return true;
  //   } else if (alliance == Alliance.Red && drivebase.getPose().getMeasureX().gt(redZone)) {
  //     return true;
  //   }

  //   return false;
  // }

  // private boolean isOnAllianceOutpostSide() {
  //   Alliance alliance = getAlliance();
  //   Distance midLine = Inches.of(158.84375);

  //   if (alliance == Alliance.Blue && drive.getPose().getMeasureY().lt(midLine)) {
  //     return true;
  //   } else if (alliance == Alliance.Red && drivebase.getPose().getMeasureY().gt(midLine)) {
  //     return true;
  //   }

  //   return false;
  // }

  // private void onZoneChanged() {
  //   if (isInAllianceZone()) {
  //     superstructure.setAimPoint(Constants.AimPoints.getAllianceHubPosition());
  //   } else {
  //     if (isOnAllianceOutpostSide()) {
  //       superstructure.setAimPoint(Constants.AimPoints.getAllianceOutpostPosition());
  //     } else {
  //       superstructure.setAimPoint(Constants.AimPoints.getAllianceFarSidePosition());
  //     }
  //   }
  // }

  /* [COMMENTED] private void onAllianceChanged(Alliance alliance) {
    currentAlliance = alliance;

    // Update aim point based on alliance
    if (alliance == Alliance.Blue) {
      superstructure.setAimPoint(Constants.AimPoints.BLUE_HUB.value);
    } else {
      superstructure.setAimPoint(Constants.AimPoints.RED_HUB.value);
    }

    System.out.println("Alliance changed to: " + alliance);
  }


   public Command defaultDriveCommand() {
       return new FieldCentricDrive(
               drive,
               () -> controller0.getLeftY(), //drive
               () -> -controller0.getLeftX(), //strafe
               () -> -controller0.getRightX(), //rotation
               () -> controller0.getHID().getYButton()); //reset odometry
   }

   public Command defaultIntakeCommand() {
      return new IntakeCommand(
              intake,
              pivot,
              () -> controller1.getHID().getRightTriggerAxis(), // In 
              () -> controller1.getHID().getLeftTriggerAxis(),  // out 
              () -> controller1.getHID().getPOV() == 180,    // up
              () -> controller1.getHID().getPOV() == 0  // down
            
      );
  }
  } 
[COMMENTED] */ 
