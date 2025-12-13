package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.follower.Follower;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.custom.CheeksKicker;
import org.firstinspires.ftc.teamcode.custom.Intake;
import org.firstinspires.ftc.teamcode.custom.Shooterv2;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
import com.bylazar.configurables.annotations.Configurable;


@TeleOp
@Configurable
public class TeleOpV4 extends OpMode{

    Intake intake = null;
    CheeksKicker cheeksKicker = null;
    Follower follower = null;
    Shooterv2 shooter = null;
    ElapsedTime elapsedTime = null;

    double ly = 0;
    double lx = 0;
    double rx = 0;
    double ry = 0;
    boolean dpadLeft = false;
    boolean dpadRight = false;
    boolean dpadUp = false;
    boolean dpadDown = false;
    boolean leftBump = false;
    boolean rightBump = false;
    double leftTrig = 0.0;
    double rightTrig = 0.0;
    boolean a = false;
    boolean b = false;
    boolean x = false;
    boolean y = false;
    boolean rightTrigPress = false;

//    double targetFlywheelVel = 1360;
    public static int rumbleDuration = 10;

    boolean lastRightBumpState = false;
    boolean lastRightTrigState = false;
    boolean lastLeftBumpState = false;
    boolean spinFlywheel = false;



    @Override
    public void init() {
        elapsedTime = new ElapsedTime();
        intake = new Intake(hardwareMap,elapsedTime);
        cheeksKicker = new CheeksKicker(hardwareMap, elapsedTime);
        follower = Constants.createFollower(hardwareMap);
        shooter = new Shooterv2(hardwareMap);


    }

    @Override
    public void start() {
        follower.startTeleOpDrive();
    }

    @Override
    public void loop() {
        //Drivetrain


        ly = -gamepad1.left_stick_y;
        lx = -gamepad1.left_stick_x;
        ry = -gamepad1.right_stick_y;
        rx = -gamepad1.right_stick_x;

        a = gamepad1.a;
        x = gamepad1.x;

        rightBump = gamepad1.right_bumper;
        leftBump = gamepad1.left_bumper;
        rightTrig = gamepad1.right_trigger;
        leftTrig = gamepad1.left_trigger;


        follower.update();
        follower.setTeleOpDrive(ly,lx,rx,true);

        if(leftTrig == 0) {
            follower.setMaxPower(1);
        } else if (leftTrig == 1) {
            follower.setMaxPower(0.20);
        } else {
            follower.setMaxPower(Math.abs(leftTrig - 1));
        }

        //intake
        if (x){
            intake.intake();
        } else if (a) {
            intake.reject();
        } else {
            intake.hold();
        }

        //flywheel
        rightTrigPress = gamepad1.right_trigger >= 0.7;

        if (rightBump && !lastRightBumpState) {
            shooter.flyWheelTarget  += 20;
        }
        lastRightBumpState = rightBump;

        if (leftBump && !lastLeftBumpState) {
            shooter.flyWheelTarget -= 20;
        }
        lastLeftBumpState = leftBump;

        if(shooter.flywheelReachedTargetVelocity()) {
            gamepad1.rumble(rumbleDuration);
        } else {
            gamepad1.stopRumble();
        }

        if (rightTrigPress && !lastRightTrigState) {
            spinFlywheel = !spinFlywheel;
        }
        lastRightTrigState = rightTrigPress;

        if (spinFlywheel){
            shooter.spinUp();
        } else {
            shooter.spinDown();
        }


        //kicker
        if (b){
            cheeksKicker.kickerExtend();
        } else {
            cheeksKicker.kickerRetract();
        }

        //cheeks
        cheeksKicker.update(gamepad1.dpad_left,gamepad1.dpad_right);

        telemetry.addData("Flywheel Velocity", shooter.flyWheelTarget);
        telemetry.addLine();
        telemetry.addData("Cheeks Kicker State", cheeksKicker.state);
        telemetry.addData("Robot Max Velocity", follower.getMaxPowerScaling());
        telemetry.addData("Flywheel reached max", shooter.flywheelReachedTargetVelocity());
        telemetry.addData("Left Trigger", leftTrig);
    }
}
