package org.firstinspires.ftc.teamcode.Teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.Data.StarRobot;

import dev.nextftc.robot.opmode.BulkReadHook;
import dev.nextftc.robot.opmode.NextOpMode;
import dev.nextftc.robot.opmode.NextTeleop;
import dev.nextftc.robot.triggers.CommandGamepad;



//@NextTeleop(name = "CheckMotor")
public class CheckMotor extends NextOpMode {

    boolean hasMatchStarted = false;
    public StarRobot starRobot;

    public CheckMotor(StarRobot starRobot) {
        super(starRobot, BulkReadHook.INSTANCE);
        this.starRobot = starRobot;
    }

    CommandGamepad gp2 = new CommandGamepad(gamepad2);


    @Override
    public void start() {
        starRobot.init().schedule();
        hasMatchStarted = true;

        gp2.a().onTrue(starRobot.getCheckMotorM().move(-0.3));
        gp2.x().onTrue(starRobot.getCheckMotorM().move(0.3));
        gp2.b().onTrue(starRobot.getCheckMotorM().move(-0.5));
        gp2.y().onTrue(starRobot.getCheckMotorM().move(-0.7));

    }
}
