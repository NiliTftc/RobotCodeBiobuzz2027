package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.pedropathing.ivy.groups.Groups.parallel;
import static dev.nextftc.units.Units.DegreesPerSecond;
import static dev.nextftc.units.Units.RotationsPerMinute;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.ControlSystem;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

import org.firstinspires.ftc.teamcode.RobotData.RingoPIDController;
import org.firstinspires.ftc.teamcode.RobotData.RobotMap;

import dev.nextftc.control.feedforward.ArmFeedforward;
import dev.nextftc.control.feedforward.GravityFeedforwardParameters;
import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.NextRobot;

public class ShooterMechanism implements Mechanism {
    NextMotor ShooterPollen = new NextMotor("1C");
    NextMotor ShooterNectar = new NextMotor("2C");
    NextServo PollenServo = new NextServo("4C");
    NextServo NectarServo = new NextServo("5C");
    RingoPIDController PID = new RingoPIDController(0.01, 0.0, 0.001);

    ArmFeedforward feedforward = new ArmFeedforward(new GravityFeedforwardParameters(0.3, 0.0, 0.01, 0.0));
    double FFoutput = feedforward.calculate(Angle, targetVelocity, 0.0);


    public Command initialize() {
//        PIDF = ControlSystem.builder()
//                .velPid(RobotMap.SHOOTER_P, RobotMap.SHOOTER_I, RobotMap.SHOOTER_D)
//                .basicFF(RobotMap.F_Active, RobotMap.F_Passive, 0.0)
//                .build();
//
//        PIDF.setGoal(new KineticState(0.0, 0.0));

        return parallel(
                instant(()-> ShooterPollen.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE)),
                instant(()-> ShooterNectar.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE))
        );
    }

    public void setTargetVelocity(double targetVelocity){
        ShooterPollen.setVelocitySetpoint(DegreesPerSecond.of(targetVelocity));
    }

    public void PollenPow(double pow){
        PID.setTarget(pow);
    }

    public Command ShooterPollenPow(double pow) {
        return infinite(()-> PollenPow(0.5));
    }

    public Command ShooterPollenStop() {
        return instant(()-> ShooterPollen.setThrottle(0.0));
    }

    public Command ShooterNectarPow(double pow) {
        return infinite(()-> ShooterNectar.setThrottle(pow));
    }

    public Command ShooterNectarStop() {
        return instant(()-> ShooterNectar.setThrottle(0.0));
    }

    public Command PollenServoMove(double pos) {
        return instant(()-> { PollenServo.setPosition(pos);});
    }

    public Command NectarServoMove(double pos) {
        return instant(()-> { NectarServo.setPosition(pos);});
    }

    public Command PollenServoZero() {
        return instant(()-> { PollenServo.setPosition(0.0);});
    }

    public Command NectarServoZero() {
        return instant(()-> { NectarServo.setPosition(0.0);});
    }
}
