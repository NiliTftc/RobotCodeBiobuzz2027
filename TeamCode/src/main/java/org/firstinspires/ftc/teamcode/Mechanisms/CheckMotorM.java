package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.ivy.Command;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;

public class CheckMotorM implements Mechanism {

    NextMotor motor = new NextMotor("0E");

    public Command move(double pow) {
        return instant(()-> motor.setThrottle(pow));
    }

}
