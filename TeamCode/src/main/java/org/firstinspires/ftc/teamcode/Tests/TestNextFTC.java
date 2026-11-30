package org.firstinspires.ftc.teamcode.Tests;

import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import org.firstinspires.ftc.teamcode.Data.StarRobot;

@NextTeleop(name = "Test NextFTC")
public class TestNextFTC extends NextOpMode {

    public TestNextFTC(StarRobot robot) {
        super(robot);
    }

    @Override
    public void periodic() {
    }
}
