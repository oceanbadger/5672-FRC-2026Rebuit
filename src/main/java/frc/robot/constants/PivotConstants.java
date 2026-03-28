package frc.robot.constants;

import com.revrobotics.spark.config.SparkMaxConfig;

import frc.robot.constants.DrivetrainConstants.PIDCoefficients;

import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;


public final class PivotConstants {

  public static final double UPPER_POSITION = -3; //-3 old value (7:27pm mar 27)
  public static final double LOWER_POSITION = -30; //53.5 old value (7:27pm mar 27)
  public static double kP = 0.1;
  public static double kI = 0;
  public static double kD = 0;

  public static final int pivotSmartCurrentLimit = 30;

  public static final SparkMaxConfig pivotConfig = new SparkMaxConfig();

    static {
         pivotConfig
          .inverted(true)
          .idleMode(IdleMode.kCoast)
          .smartCurrentLimit(pivotSmartCurrentLimit)
          .openLoopRampRate(0.0)
          .closedLoopRampRate(0.0);

          pivotConfig.softLimit
          .forwardSoftLimit(-2.5)
          .reverseSoftLimit(-54)//PivotConstants.UPPER_POSITION
          .forwardSoftLimitEnabled(true)
          .reverseSoftLimitEnabled(true);

          //Limit on other side

          pivotConfig.closedLoop
            .p(kP)
            .i(kI)
            .d(kD);
      
    }

  public static PIDCoefficients upCoefficients = new PIDCoefficients(0.03, 0.0, 0.00);
  public static PIDCoefficients downCoefficients = new PIDCoefficients(0.03, 0.0, 0.00);

 }