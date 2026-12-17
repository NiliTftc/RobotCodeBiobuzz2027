package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Data.RingoPIDFController;
import org.firstinspires.ftc.teamcode.Data.RobotMap;

import dev.nextftc.hardware.actuators.NextCRServo;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.Telemetry;
import dev.nextftc.units.Units;
import dev.nextftc.units.measuretypes.AngularVelocity;

public class ShooterMechanism implements Mechanism {

    public NextMotor ShooterPollen = new NextMotor(
            "1C",
            Units.Radians.of(2.0 * Math.PI / RobotMap.TICKS_PER_REV)
    );
    NextCRServo launchServo = new NextCRServo("01C").reverse();
    NextServo ServoPollen = new NextServo("03C");
    NextServo ServoPollenBlock = new NextServo("04C");

//    private final ElapsedTime timer = new ElapsedTime();

//    double runtime = timer.seconds();
//    double deltaTime;
//    double previousTime = 0;

//    AngularVelocity ShooterVelocity;

//    double ShooterRadians;
//    public double ShooterVel;

//    double PIDFPower;

//    public boolean IsShooterVelHigh = false;

//    RingoPIDFController pidf = new RingoPIDFController(0.01, 0.0, 0.0001, 0.0001);

    @Override
    public void periodic() {
//        runtime = timer.seconds();
//        deltaTime = runtime - previousTime;
//        previousTime = runtime;

//        ShooterVelocity = ShooterPollen.getEncoderVelocity();
//
//        ShooterRadians = ShooterVelocity.into(Units.RadiansPerSecond);
//
//        ShooterVel = ShooterRadians * RobotMap.TICKS_PER_REV / (2.0 * Math.PI);

//        PIDFPower = pidf.calculateOutput(ShooterVel, deltaTime);
//        ShooterPollen.setThrottle(PIDFPower);


//        Telemetry.log("PIDFPower:", PIDFPower);
//        Telemetry.log("target:", pidf.getTarget());
//        Telemetry.log("ShooterVel:", ShooterVel);
//        Telemetry.log("ShooterRadians:", ShooterRadians);
//        Telemetry.update();
    }

    public Command initialize() {
        return instant(()-> ShooterPollen.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.FLOAT));
    }

//    public Command ShootPIDF(double speed) {
//        return instant(()-> pidf.setTarget(speed));
//    }

    public Command Shoot(double speed) {
        return instant(()-> ShooterPollen.setThrottle(speed));
    }

    public Command BlockerPollenPos(double pos) {
        return instant(()-> ServoPollenBlock.setPosition(pos));
    }

    public Command AnglePollenPos(double pos) {
        return instant(() -> {
            ServoPollen.setPosition(pos);
        });
    }

    public Command ServoLaunch(double pow) {
        return instant(()-> launchServo.setPower(pow));
    }
}
