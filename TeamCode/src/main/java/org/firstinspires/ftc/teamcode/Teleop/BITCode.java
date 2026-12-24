package org.firstinspires.ftc.teamcode.Teleop;

import org.firstinspires.ftc.teamcode.Data.StarRobot;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;

//@NextTeleop(name = "BIT Code")
public class BITCode extends NextOpMode {

    boolean hasMatchStarted = false;
    public StarRobot starRobot;

    public BITCode(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;
    }

    CommandGamepad gp2 = new CommandGamepad(gamepad2);

    @Override
    public void start() {
        starRobot.init().schedule();
        hasMatchStarted = true;

    }

}
