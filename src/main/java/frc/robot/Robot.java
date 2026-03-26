package frc.robot;

import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

public class Robot extends TimedRobot {

  private RobotContainer m_robotContainer;
  private Command m_autonomousCommand;

  @Override
  public void robotInit() {
    m_robotContainer = new RobotContainer();
  }

  @Override
  public void robotPeriodic() {
    // Runs the CommandScheduler — REQUIRED
    CommandScheduler.getInstance().run();
  }

  @Override
  public void disabledInit() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void autonomousInit() {
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    if (m_autonomousCommand != null) {
      m_autonomousCommand.schedule();
    }
  }

  @Override
  public void autonomousPeriodic() {}

  @Override
  public void teleopInit() {
    // Stop autonomous if it is running
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }

    // DO NOT set default commands here — DriverControls does that already.
  }

  @Override
  public void teleopPeriodic() {}

  @Override
  public void testInit() {
    // Cancel all running commands when entering Test mode
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void simulationInit() {}

  @Override
  public void simulationPeriodic() {}
}


/* [COMMENTED] package frc.robot;

import org.ironmaple.simulation.SimulatedArena;
import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
// If you want to stream AdvantageKit logs to NT later, this is the one to use.
// Keep it commented while you’re debugging the NT issue to avoid confusion.
// import org.littletonrobotics.junction.networktables.NT4Publisher;

import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableEntry;

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

import frc.robot.util.CommandsLogging;
import frc.robot.util.maplesim.Arena2026Rebuilt;

public class Robot extends LoggedRobot {
  private Command m_autonomousCommand;
  private RobotContainer m_robotContainer;
  private SimulatedArena arena;

  public Robot() {
    // ----- AdvantageKit setup -----
    Logger.recordMetadata("ProjectName", "CA_Ri3D_2026");

    // If you had AdvantageKit -> NT output, leave commented for now while debugging:
    // Logger.addDataReceiver(new NT4Publisher());

    // if (isReal()) {
    //   Logger.addDataReceiver(new WPILOGWriter()); // Example: log to USB
    // }

    Logger.start();

    // ---------- NT WORKAROUND: pre-create the topic so SetProperties won't warn ----------
    // Some NT client is attempting to SetProperties({"unit":"second"}) on
    // "/Mechanisms/Turret/loopTime" before any publisher exists.
    // Creating the topic here (and making it persistent) eliminates the warning.
    NetworkTableInstance inst = NetworkTableInstance.getDefault();

    // Build the path safely using tables
    NetworkTable mechTable   = inst.getTable("Mechanisms");
    NetworkTable turretTable = mechTable.getSubTable("Turret");
    NetworkTableEntry loopTimeEntry = turretTable.getEntry("loopTime");

    // Create the topic immediately with an initial value
    loopTimeEntry.setDouble(0.0);

    // Optional but recommended: keep the initial value across restarts
    loopTimeEntry.setPersistent();

    // ---------- NT WORKAROUND: Shooter & IntakeRoller loopTime ----------
NetworkTable shooterTable = mechTable.getSubTable("Shooter");
NetworkTableEntry shooterLoop = shooterTable.getEntry("loopTime");
shooterLoop.setDouble(0.0);
shooterLoop.setPersistent();

NetworkTable intakeRollerTable = mechTable.getSubTable("IntakeRoller");
NetworkTableEntry intakeLoop = intakeRollerTable.getEntry("loopTime");
intakeLoop.setDouble(0.0);
intakeLoop.setPersistent();
// -------------------------------------------------------------------

    // If you want to diagnose who’s connecting/setting properties, you can temporarily
    // uncomment this block to print connection and topic events to RioLog:
    /*
    inst.addConnectionListener(true, e -> {
      System.out.println("[NT4] " + (e.connected ? "CONNECTED" : "DISCONNECTED")
          + " remote=" + e.remote_ip + ":" + e.remote_port
          + " name=" + e.remote_id);
    });
    inst.addListener(
        inst.getTopic(""),
        java.util.EnumSet.of(
            edu.wpi.first.networktables.Topic.NotificationKind.kTopic,
            edu.wpi.first.networktables.Topic.NotificationKind.kPublish,
            edu.wpi.first.networktables.Topic.NotificationKind.kUnpublish,
            edu.wpi.first.networktables.Topic.NotificationKind.kProperties),
        ev -> {
          var t = ev.topic;
          System.out.println("[NT4] " + ev.kind + " topic=" + t.getName());
          if (ev.kind == edu.wpi.first.networktables.Topic.NotificationKind.kProperties) {
            System.out.println("       properties=" + t.getProperties());
          }
        });
    */
    // -------------------------------------------------------------------------------------

    // ----- Command logging callbacks -----
    /* [COMMENTED] CommandScheduler.getInstance().onCommandInitialize(CommandsLogging::commandStarted);
    CommandScheduler.getInstance().onCommandFinish(CommandsLogging::commandEnded);
    CommandScheduler.getInstance().onCommandInterrupt((interrupted, interrupting) -> {
      interrupting.ifPresent(
          interrupter -> CommandsLogging.runningInterrupters.put(interrupter, interrupted));
      CommandsLogging.commandEnded(interrupted);
    });

    // ----- Construct subsystems/RobotContainer LAST -----
    m_robotContainer = new RobotContainer();
  }

  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();

    // Log running commands and subsystem requirements
    CommandsLogging.logRunningCommands();
    CommandsLogging.logRequiredSubsystems();

    if (Robot.isSimulation()) {
      Pose3d[] fuelPoses = arena.getGamePiecesArrayByType("Fuel");
      Logger.recordOutput("FieldSimulation/FuelPoses", fuelPoses);
    }

    // Logger.recordOutput("FieldSimulation/RobotPose", m_robotContainer.getRobotPose());
    // Logger.recordOutput(
    //     "FieldSimulation/TargetPose",
    //     m_robotContainer.getSwerveDrive().field.getObject("targetPose").getPose()
    // // );
    // Logger.recordOutput("FieldSimulation/AimDirection", m_robotContainer.getAimDirection());
    // Logger.recordOutput("FieldSimulation/AimTarget",
    //     new Pose3d(m_robotContainer.getAimPoint(), Rotation3d.kZero));
  }

  @Override public void disabledInit() {}
  @Override public void disabledPeriodic() {}

  @Override
  public void autonomousInit() {
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();
    if (m_autonomousCommand != null) {
   //   m_autonomousCommand.schedule(); 
   CommandScheduler.getInstance().schedule(m_autonomousCommand);
    }
  }

  @Override public void autonomousPeriodic() {}

  @Override
  public void teleopInit() {
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
      m_robotContainer.drive.setDefaultCommand(m_robotContainer.defaultDriveCommand());
      m_robotContainer.intake.setDefaultCommand(m_robotContainer.defaultIntakeCommand());

    }
  }

  @Override public void teleopPeriodic() {}

  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }

  @Override public void testPeriodic() {}

  @Override
  public void simulationInit() {
    // Reset old MapleSim world, then build the 2026 arena
    SimulatedArena.getInstance().shutDown();
    SimulatedArena.overrideInstance(new Arena2026Rebuilt());
    arena = SimulatedArena.getInstance();
    // arena.addDriveTrainSimulation(m_robotContainer.getSwerveDrive().getMapleSimDrive().get());
  }

  @Override
  public void simulationPeriodic() {
    arena.simulationPeriodic();
  }
}


//********************************************************************* 
//package frc.robot;

//import org.ironmaple.simulation.SimulatedArena;
//import org.littletonrobotics.junction.LoggedRobot;
//import org.littletonrobotics.junction.Logger;
//import org.littletonrobotics.junction.networktables.NT4Publisher; // AdvantageKit data receiver (optional)

// WPILib NT4 (for the workaround)
//import edu.wpi.first.networktables.NetworkTableInstance;
//import edu.wpi.first.networktables.PubSubOptions;

//import edu.wpi.first.math.geometry.Pose3d;
//import edu.wpi.first.math.geometry.Rotation3d;
//import edu.wpi.first.wpilibj2.command.Command;
//import edu.wpi.first.wpilibj2.command.CommandScheduler;
//import frc.robot.util.CommandsLogging;
//import frc.robot.util.maplesim.Arena2026Rebuilt;

//package frc.robot;

//import org.ironmaple.simulation.SimulatedArena;
//import org.littletonrobotics.junction.LoggedRobot;
//import org.littletonrobotics.junction.Logger;
//import org.littletonrobotics.junction.networktables.NT4Publisher; // AdvantageKit data receiver (optional)

// WPILib NT4 (for the workaround)
//import edu.wpi.first.networktables.NetworkTableInstance;
//import edu.wpi.first.networktables.PubSubOptions;

//import edu.wpi.first.math.geometry.Pose3d;
//import edu.wpi.first.math.geometry.Rotation3d;
//import edu.wpi.first.wpilibj2.command.Command;
//import edu.wpi.first.wpilibj2.command.CommandScheduler;
//import frc.robot.util.CommandsLogging;
//import frc.robot.util.maplesim.Arena2026Rebuilt;

//public class Robot extends LoggedRobot {
  //private Command m_autonomousCommand;
  //private RobotContainer m_robotContainer;
  //private SimulatedArena arena;


  //public Robot() {
    // AdvantageKit metadata/logging setup
    //Logger.recordMetadata("ProjectName", "CA_Ri3D_2026");

    // If you had AdvantageKit → NT output, keep commented while debugging the NT warning
    // Logger.addDataReceiver(new NT4Publisher());

    //if (isReal()) {
      // Logger.addDataReceiver(new WPILOGWriter());
    //}

    //Logger.start();

    // ---------- NT WORKAROUND: pre-create the topic so SetProperties won't warn ----------
    // If some client attempts to SetProperties({"unit":"second"}) on this path,
    // creating it here (retained) prevents the "unpublished topic" warning.
    //var inst = NetworkTableInstance.getDefault();
    //var topic = inst.getDoubleTopic("/Mechanisms/Turret/loopTime");
    //var pub = topic.publish(new PubSubOptions().setRetained(true));
    //pub.set(0.0);
    // -------------------------------------------------------------------------------------

    // Register command logging callbacks
    //CommandScheduler.getInstance().onCommandInitialize(CommandsLogging::commandStarted);
    //CommandScheduler.getInstance().onCommandFinish(CommandsLogging::commandEnded);
    //CommandScheduler.getInstance().onCommandInterrupt((interrupted, interrupting) -> {
      //interrupting.ifPresent(
          //interrupter -> CommandsLogging.runningInterrupters.put(interrupter, interrupted));
      //CommandsLogging.commandEnded(interrupted);
    //});

    // Construct containers/subsystems LAST so the workaround has already executed
    //m_robotContainer = new RobotContainer();
  //}

  //@Override
  //public void robotPeriodic() {
    //CommandScheduler.getInstance().run();

    // Log running commands and subsystem requirements
    //CommandsLogging.logRunningCommands();
    //CommandsLogging.logRequiredSubsystems();

    //if (Robot.isSimulation()) {
      //Pose3d[] fuelPoses = arena.getGamePiecesArrayByType("Fuel");
      //Logger.recordOutput("FieldSimulation/FuelPoses", fuelPoses);
    //}

    //Logger.recordOutput("FieldSimulation/RobotPose", m_robotContainer.getRobotPose());
    //Logger.recordOutput(
        //"FieldSimulation/TargetPose",
        //m_robotContainer.getSwerveDrive().field.getObject("targetPose").getPose()
    //);
    //Logger.recordOutput("FieldSimulation/AimDirection", m_robotContainer.getAimDirection());
    //Logger.recordOutput("FieldSimulation/AimTarget",
        //new Pose3d(m_robotContainer.getAimPoint(), Rotation3d.kZero));
  //}

  //@Override public void disabledInit() {}
  //@Override public void disabledPeriodic() {}

  //@Override
  //public void autonomousInit() {
    //m_autonomousCommand = m_robotContainer.getAutonomousCommand();
    //if (m_autonomousCommand != null) {
      //m_autonomousCommand.schedule();
    //}
  //}

  //@Override public void autonomousPeriodic() {}

  //@Override
  //public void teleopInit() {
    //if (m_autonomousCommand != null) {
      //m_autonomousCommand.cancel();
    //}
  //}

  //@Override public void teleopPeriodic() {}

  //@Override
  //public void testInit() {
    //CommandScheduler.getInstance().cancelAll();
  //}

  //@Override public void testPeriodic() {}

  //@Override
  //public void simulationInit() {
    // Reset old MapleSim world, then build the 2026 arena
    //SimulatedArena.getInstance().shutDown();
    //SimulatedArena.overrideInstance(new Arena2026Rebuilt());
    //arena = SimulatedArena.getInstance();
    // arena.addDriveTrainSimulation(m_robotContainer.getSwerveDrive().getMapleSimDrive().get());
  //}

  //@Override
  //public void simulationPeriodic() {
    //arena.simulationPeriodic();
  //}
//}

//public class Robot extends LoggedRobot {
  //private Command m_autonomousCommand;
  //private RobotContainer m_robotContainer;
  //private SimulatedArena arena;

  //public Robot() {
    // AdvantageKit metadata/logging setup
    //Logger.recordMetadata("ProjectName", "CA_Ri3D_2026");

    // If you had AdvantageKit → NT output, keep commented while debugging the NT warning
    // Logger.addDataReceiver(new NT4Publisher());

    //if (isReal()) {
      // Logger.addDataReceiver(new WPILOGWriter());
    //}

    //Logger.start();

    // ---------- NT WORKAROUND: pre-create the topic so SetProperties won't warn ----------
    // If some client attempts to SetProperties({"unit":"second"}) on this path,
    // creating it here (retained) prevents the "unpublished topic" warning.
    //var inst = NetworkTableInstance.getDefault();
    //var topic = inst.getDoubleTopic("/Mechanisms/Turret/loopTime");
    //var pub = topic.publish(new PubSubOptions().setRetained(true));
    //pub.set(0.0);
    // -------------------------------------------------------------------------------------

    // Register command logging callbacks
    //CommandScheduler.getInstance().onCommandInitialize(CommandsLogging::commandStarted);
    //CommandScheduler.getInstance().onCommandFinish(CommandsLogging::commandEnded);
    //CommandScheduler.getInstance().onCommandInterrupt((interrupted, interrupting) -> {
      //interrupting.ifPresent(
          //interrupter -> CommandsLogging.runningInterrupters.put(interrupter, interrupted));
      //CommandsLogging.commandEnded(interrupted);
    //});

    // Construct containers/subsystems LAST so the workaround has already executed
    //m_robotContainer = new RobotContainer();
  //}

  //@Override
  //public void robotPeriodic() {
    //CommandScheduler.getInstance().run();

    // Log running commands and subsystem requirements
    //CommandsLogging.logRunningCommands();
    //CommandsLogging.logRequiredSubsystems();

    //if (Robot.isSimulation()) {
      //Pose3d[] fuelPoses = arena.getGamePiecesArrayByType("Fuel");
      //Logger.recordOutput("FieldSimulation/FuelPoses", fuelPoses);
    //}

    //Logger.recordOutput("FieldSimulation/RobotPose", m_robotContainer.getRobotPose());
    //Logger.recordOutput(
      //  "FieldSimulation/TargetPose",
       // m_robotContainer.getSwerveDrive().field.getObject("targetPose").getPose()
    //);
    //Logger.recordOutput("FieldSimulation/AimDirection", m_robotContainer.getAimDirection());
    //Logger.recordOutput("FieldSimulation/AimTarget",
      //  new Pose3d(m_robotContainer.getAimPoint(), Rotation3d.kZero));
  //}

  //@Override public void disabledInit() {}
  //@Override public void disabledPeriodic() {}

  //@Override
  //public void autonomousInit() {
    //m_autonomousCommand = m_robotContainer.getAutonomousCommand();
    //if (m_autonomousCommand != null) {
     // m_autonomousCommand.schedule();
    //}
  //}

  //@Override public void autonomousPeriodic() {}

  //@Override
  //public void teleopInit() {
    //if (m_autonomousCommand != null) {
      //m_autonomousCommand.cancel();
    //}
  //}

  //@Override public void teleopPeriodic() {}

  //@Override
  //public void testInit() {
    //CommandScheduler.getInstance().cancelAll();
  //}

  //@Override public void testPeriodic() {}

  //@Override
  //public void simulationInit() {
    // Reset old MapleSim world, then build the 2026 arena
    //SimulatedArena.getInstance().shutDown();
    //SimulatedArena.overrideInstance(new Arena2026Rebuilt());
    //arena = SimulatedArena.getInstance();
    // arena.addDriveTrainSimulation(m_robotContainer.getSwerveDrive().getMapleSimDrive().get());
  //}

  //@Override
  //public void simulationPeriodic() {
    //arena.simulationPeriodic();
  //}
//}

/*package frc.robot;

import org.ironmaple.simulation.SimulatedArena;
import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;

//Added lines 9 adn 10 to fix network table issue and 13
import edu.wpi.first.networktables.NetworkTableInstance;
//import edu.wpi.first.networktables.NT4Publisher;


import edu.wpi.first.networktables.PubSubOptions;  // <-- use this

import edu.wpi.first.math.geometry.Pose3d;
import edu.wpi.first.math.geometry.Rotation3d;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.util.CommandsLogging;
import frc.robot.util.maplesim.Arena2026Rebuilt;

//******************Added to check */

/* 
public Robot() {
  Logger.recordMetadata("ProjectName", "CA_Ri3D_2026"); // Set a metadata value

  // If you previously had this enabled, it's okay to keep it commented for now
  // Logger.addDataReceiver(new NT4Publisher()); // Publish data to NetworkTables

  if (isReal()) {
    // Logger.addDataReceiver(new WPILOGWriter()); // Log to a USB stick ("/U/logs")
  }

  Logger.start();

  // ---------- NT WORKAROUND: pre-create the topic so SetProperties won't warn ----------
  var inst = NetworkTableInstance.getDefault();
  var topic = inst.getDoubleTopic("/Mechanisms/Turret/loopTime");
  // Publish as retained so the topic persists on the server
  var pub = topic.publish(NT4Publisher.PubSubOptions.create().setRetained(true));
  pub.set(0.0); // The topic now exists; clients can set properties safely
  // -------------------------------------------------------------------------------------

  // Register command logging callbacks with CommandScheduler
  CommandScheduler.getInstance().onCommandInitialize(CommandsLogging::commandStarted);
  CommandScheduler.getInstance().onCommandFinish(CommandsLogging::commandEnded);
  CommandScheduler.getInstance()
      .onCommandInterrupt(
          (interrupted, interrupting) -> {
            interrupting.ifPresent(
                interrupter -> CommandsLogging.runningInterrupters.put(interrupter, interrupted));
            CommandsLogging.commandEnded(interrupted);
          });

  // Keep this LAST so if a subsystem throws during construction, the workaround has already run
  m_robotContainer = new RobotContainer();
}

//****************above added */



//public class Robot extends LoggedRobot {
  //private Command m_autonomousCommand;

  //private final RobotContainer m_robotContainer;
  //private SimulatedArena arena;

  //public Robot() {
    //Logger.recordMetadata("ProjectName", "CA_Ri3D_2026"); // Set a metadata value

    //*************commented out ln 26 to test NT4 error */

    //Logger.addDataReceiver(new NT4Publisher()); // Publish data to NetworkTables

    //if (isReal()) {
      // Logger.addDataReceiver(new WPILOGWriter()); // Log to a USB stick ("/U/logs")
    //}

    //Logger.start();

    // Register command logging callbacks with CommandScheduler
    //CommandScheduler.getInstance().onCommandInitialize(CommandsLogging::commandStarted);
    //CommandScheduler.getInstance().onCommandFinish(CommandsLogging::commandEnded);
    //CommandScheduler.getInstance()
        //.onCommandInterrupt(
          //  (interrupted, interrupting) -> {
             // interrupting.ifPresent(
               //   interrupter -> CommandsLogging.runningInterrupters.put(interrupter, interrupted));
             // CommandsLogging.commandEnded(interrupted);
           // });

    //m_robotContainer = new RobotContainer();
  //}

  //@Override
  //public void robotPeriodic() {
    //CommandScheduler.getInstance().run();

    // Log running commands and subsystem requirements
    //CommandsLogging.logRunningCommands();
    //CommandsLogging.logRequiredSubsystems();

    //if (Robot.isSimulation()) {
      //Pose3d[] fuelPoses = arena.getGamePiecesArrayByType("Fuel");
      //Logger.recordOutput("FieldSimulation/FuelPoses", fuelPoses);
    //}

    //Logger.recordOutput("FieldSimulation/RobotPose", m_robotContainer.getRobotPose());
    //Logger.recordOutput("FieldSimulation/TargetPose",
      //  m_robotContainer.getSwerveDrive().field.getObject("targetPose").getPose());
   // Logger.recordOutput("FieldSimulation/AimDirection", m_robotContainer.getAimDirection());
   // Logger.recordOutput("FieldSimulation/AimTarget", new Pose3d(m_robotContainer.getAimPoint(), Rotation3d.kZero));
  //}

  //@Override
  //public void disabledInit() {
 // }

  //@Override
  //public void disabledPeriodic() {
  //}

  //@Override
  //public void autonomousInit() {
    //m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    // schedule the autonomous command (example)
    //if (m_autonomousCommand != null) {
      //m_autonomousCommand.schedule();
   // }
 // }

  //@Override
  //public void autonomousPeriodic() {
  //}

  //@Override
  //public void teleopInit() {
    //if (m_autonomousCommand != null) {
      //m_autonomousCommand.cancel();
    //}
  //}

  //@Override
  //public void teleopPeriodic() {
  //}

  //@Override
  //public void testInit() {
    //CommandScheduler.getInstance().cancelAll();
 // }

 // @Override
 // public void testPeriodic() {
 // }

 // @Override
 // public void simulationInit() {
    // Shut down the old arena instance first to release ownership of all bodies
    // (including the drivetrain) so they can be added to a new physics world
  //  SimulatedArena.getInstance().shutDown();

   // SimulatedArena.overrideInstance(new Arena2026Rebuilt());

   // arena = SimulatedArena.getInstance();

    //arena.addDriveTrainSimulation(m_robotContainer.getSwerveDrive().getMapleSimDrive().get());
  //}

  //@Override
  //public void simulationPeriodic() {
    //arena.simulationPeriodic();
  //}
//}