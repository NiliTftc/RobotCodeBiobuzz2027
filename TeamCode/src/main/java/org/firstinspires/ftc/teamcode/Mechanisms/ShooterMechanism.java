package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.pedropathing.api.PoseFactory.radians;

import android.icu.util.Output;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Data.FieldMap;
import org.firstinspires.ftc.teamcode.Data.RingoPIDController;
import org.firstinspires.ftc.teamcode.Data.RingoPIDFController;
import org.firstinspires.ftc.teamcode.Data.RobotMap;

import dev.nextftc.control.feedforward.ArmFeedforward;
import dev.nextftc.control.feedforward.GravityFeedforwardParameters;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.Telemetry;
import dev.nextftc.units.Units;
import dev.nextftc.units.measuretypes.Angle;
import dev.nextftc.units.measuretypes.AngularVelocity;
import dev.nextftc.units.unittypes.AngularVelocityUnit;

public class ShooterMechanism implements Mechanism {

    NextMotor ShooterPollen = new NextMotor(
            "1C",
            Units.Radians.of(2.0 * Math.PI / RobotMap.TICKS_PER_REV)
    );
    NextServo ServoPollen = new NextServo("05C");
    NextServo ServoPollenBlock = new NextServo("06C");

    private final ElapsedTime timer = new ElapsedTime();

    double runtime = timer.seconds();
    double deltaTime;
    double previousTime = 0;

    AngularVelocity ShooterVelocity;

    double ShooterRadians;

    double ShooterVel;
    double PIDFPower;

    RingoPIDFController pidf = new RingoPIDFController(0.01, 0.0, 0.001, 0.000_000_001);

    @Override
    public void periodic() {
        runtime = timer.seconds();
        deltaTime = runtime - previousTime;
        previousTime = runtime;

        ShooterVelocity = ShooterPollen.getEncoderVelocity();

        ShooterRadians = ShooterVelocity.into(Units.RadiansPerSecond);

        ShooterVel = ShooterRadians * RobotMap.TICKS_PER_REV / (2.0 * Math.PI);

        PIDFPower = pidf.calculateOutput(ShooterVel, deltaTime);
        ShooterPollen.setThrottle(PIDFPower);


        Telemetry.log("PIDFPower:", PIDFPower);
        Telemetry.log("target:", pidf.getTarget());
        Telemetry.log("Encoder:", ShooterPollen.getEncoderVelocity());
        Telemetry.update();

    }

    public Command initialize() {
        return instant(()-> ShooterPollen.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.FLOAT));
    }

    public Command Shoot(double speed) {
        return instant(()-> pidf.setTarget(speed));
    }
}
