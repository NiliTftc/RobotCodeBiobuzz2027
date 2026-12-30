package org.firstinspires.ftc.teamcode.Data;

import static dev.nextftc.units.Units.Degrees;

import org.firstinspires.ftc.teamcode.Mechanisms.TurretLimelightMechanism;

import dev.nextftc.units.measuretypes.Angle;

public class RobotMap {
    public static StarRobot starRobot;
    public static final double BLOCKER_POS_CLOSE = 0.25;
    public static final double BLOCKER_POS_OPEN = 0;

    public static final double INTAKE_POWER = -1;
    public static final double INTAKE_REVERSE_POWER = 1;

    public static final double TICKS_PER_REV = 28.0;

    public static final double SHOOTER_SPEED = 1100;
    public static final double SHOOTER_SPEED_STOP = 600;

    public static final double SHOOTER_SERVO_CLOSE = 0.5 ;
    public static final double SHOOTER_SERVO_FAR = 0.9;

    public static double TURRET_GEAR_RATIO_ = 360 * ( 1 / ((((1 + ((double) 46 / 17))) * ( 1 + ((double) 46 / 11))) * 28));
    public static double TURRET_GEAR_RATIO = (double) ((1 + (46 / 11)) * 28) / 21 / 78 / 8.2222222;
}
