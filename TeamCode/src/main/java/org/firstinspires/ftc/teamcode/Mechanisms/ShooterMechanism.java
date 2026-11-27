package org.firstinspires.ftc.teamcode.Mechanisms;

import static dev.nextftc.units.Units.DegreesPerSecond;
import static dev.nextftc.units.Units.RotationsPerMinute;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.PIDCoefficients;

import org.firstinspires.ftc.teamcode.RobotData.PIDController;

import dev.nextftc.hardware.RobotController;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;

public class ShooterMechanism implements Mechanism {
    NextMotor ShooterPollen = new NextMotor(RobotController.controlHub(), 1);
    NextMotor ShooterNectar = new NextMotor(RobotController.controlHub(), 2);
    NextServo PollenServo = new NextServo(RobotController.controlHub(), 4);
    NextServo NectarServo = new NextServo(RobotController.controlHub(), 5);
    PIDController PID = new PIDController(0.01, 0.0, 0.001);


    public void setTargetVelocity(double targetVelocity){
        ShooterPollen.setVelocitySetpoint(DegreesPerSecond.of(targetVelocity));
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

    public double PollenPow(double pow){
        PID.setTarget(pow);
        return pow;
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
