// George Limelightv2 12/20/25

package org.firstinspires.ftc.teamcode.teleop;

import static org.firstinspires.ftc.teamcode.pedroPathing.Tuning.draw;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.field.FieldManager;
import com.pedropathing.geometry.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;

import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.utils.LimelightApriltagHeadingLockV2;

import com.bylazar.field.PanelsField;
import com.bylazar.field.Style;

import java.util.List;

@Configurable
@TeleOp(name = "George Limelight", group = "TeleOp")
public class GeorgeLimelight extends OpMode {
    JoinedTelemetry joinedTelemetry;
    private Limelight3A limelight;
    private IMU imu;
    private static final FieldManager panelsField = PanelsField.INSTANCE.getField(); // This gets the panels field (the one on the dashboard)
    private LimelightApriltagHeadingLockV2 tagLock; // April Tag locking
    private DcMotor leftFront = null;
    private DcMotor rightFront = null;
    private DcMotor leftBack = null;
    private DcMotor rightBack = null;
    @Override
    public void init() {
        joinedTelemetry = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry); // Set up panels joined tele.

        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0); // Set pipeline to 1 - for the training bot
        imu = hardwareMap.get(IMU.class, "imu");
        // Set hub orientation because the hub has a imu built in
        RevHubOrientationOnRobot revHubOrientationOnRobot = new RevHubOrientationOnRobot(RevHubOrientationOnRobot.LogoFacingDirection.FORWARD, RevHubOrientationOnRobot.UsbFacingDirection.UP);
        imu.initialize(new IMU.Parameters(revHubOrientationOnRobot)); // Give the imu the starting orientation
        tagLock = new LimelightApriltagHeadingLockV2(hardwareMap);

        // How fast to update telemetry
        telemetry.setMsTransmissionInterval(11);

        // Mapping motors to names
        leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        leftBack = hardwareMap.get(DcMotor.class, "leftBack");
        rightBack = hardwareMap.get(DcMotor.class, "rightBack");

        // Setting motor directions so they don't make the bot go in circles
        leftFront.setDirection(DcMotor.Direction.REVERSE);
        rightFront.setDirection(DcMotor.Direction.FORWARD);
        rightBack.setDirection(DcMotor.Direction.FORWARD);
        leftBack.setDirection(DcMotor.Direction.FORWARD);
    }

    @Override
    public void start() {
        limelight.start(); // Start polling data from limelight
    }

    @Override
    public void loop() {
        // -1 == left stick forward
        // 1 == left stick backward
        // hence the inversion
        double leftStickY = -gamepad1.left_stick_y;

        // 1 == left stick right
        // -1 == left stick left
        double leftStickX = gamepad1.left_stick_x;

        // -1 == left stick forward
        // 1 == left stick backward
        // hence the inversion
        double rightStickY = -gamepad1.right_stick_y;

        // 1 == right stick right
        // -1 == right stick left
        double rightStickX = gamepad1.right_stick_x;

        // 1 = Pressed Down
        // 0 = Not Pressed Down
        boolean leftBump = gamepad1.left_bumper;
        boolean rightBump = gamepad1.right_bumper;

        // Range from 0-1
        double leftTrigger = gamepad1.left_trigger;
        double rightTrigger = gamepad1.right_trigger;

        // Get robot orientation and update
        YawPitchRollAngles orientation = imu.getRobotYawPitchRollAngles();
        limelight.updateRobotOrientation(orientation.getYaw());

        // Get latest limelight result
        LLResult result = limelight.getLatestResult();

        if (result.isValid()) {
            Pose3D botpose1 = result.getBotpose();     // Megatag1 pose set
            Pose3D botpose2 = result.getBotpose_MT2(); // Megatag2 pose set

            List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();

            // Extract X and Y coordinates
            double pose1X = botpose1.getPosition().x;
            double pose1Y = botpose1.getPosition().y;

            double pose2X = botpose2.getPosition().x;
            double pose2Y = botpose2.getPosition().y;

            // Estimate apriltag location
            double heading = Math.toRadians(orientation.getYaw());
            double tag1X = pose1X + result.getBotposeAvgDist() * Math.cos(heading);
            double tag1Y = pose1Y + result.getBotposeAvgDist() * Math.sin(heading);

            double tag2X = pose2X + result.getBotposeAvgDist() * Math.cos(heading);
            double tag2Y = pose2X + result.getBotposeAvgDist() * Math.sin(heading);

            // Plot points on the field
            drawPoint(pose1X, pose1Y, "#FF0000"); // red = Megatag1
            drawPoint(pose2X, pose2Y, "#0000FF"); // blue = Megatag2

            // Plot estimated AprilTag positions
            drawPoint(tag1X, tag1Y, "#FFA500"); // orange = Megatag1
            drawPoint(tag2X, tag2Y, "#00FFFF"); // cyan = Megatag2
            drawPoint(fiducials.get(0).getTargetPoseRobotSpace().getPosition().x*39.37, fiducials.get(0).getTargetPoseRobotSpace().getPosition().y*39.37, "#6500FF"); // purple = Built in

            // Update field
            panelsField.update();

            joinedTelemetry.addData("Megatag1 (X,Y)", "(%.2f, %.2f)", pose1X, pose1Y);
            joinedTelemetry.addData("Megatag2 (X,Y)", "(%.2f, %.2f)", pose2X, pose2Y);
            joinedTelemetry.addData("Target Tx", result.getTx()); // Google these but they are just the offsets from the middle of the apriltag
            joinedTelemetry.addData("Target Ty", result.getTy());
            joinedTelemetry.addLine();
//            joinedTelemetry.addData("Botpose MT1", botpose1.toString()); // Fetches bot position IN METERS
//            joinedTelemetry.addData("Botpose MT2", botpose2.toString());
            joinedTelemetry.addLine();
            joinedTelemetry.addData("Graph MT1", "%.2f, %.2f", pose1X*39.37, pose1Y*39.37); // Position in inches
            joinedTelemetry.addData("Graph MT2", "%.2f, %.2f", pose2X*39.37, pose2Y*39.37);
            joinedTelemetry.addLine();
            joinedTelemetry.addData("LL id", fiducials.get(0).getFiducialId());
            joinedTelemetry.addData("LL AT DIST", result.getBotposeAvgDist());
        } else {
            joinedTelemetry.addData("Limelight", "No valid data");
        }

        joinedTelemetry.addData("Heading", orientation.getYaw()); // Get heading

        if(rightBump) {
            imu.resetYaw();
        }

        double turn = rightStickX;
        if (gamepad1.a && result.isValid()) {
//            turn += tagLock.update(result.getTx());
            tagLock.update(result.getTx());
            joinedTelemetry.addData("Turn", turn);
        } else {
            tagLock.reset();
        }

        joinedTelemetry.update();

        double d = Math.max(Math.abs(leftStickY) + Math.abs(leftStickX) + Math.abs(turn), 1);
        drive(leftStickY, leftStickX, turn, d, leftBump);
    }

    public static void drawPoint(double x, double y, String colorHex) {
        panelsField.setStyle(new Style("", colorHex, 1.0)); // Set styelssssss
        panelsField.moveCursor(x*39.37, y*39.37); // Move curser
        panelsField.circle(2); // radius = 2 units
    }

    public void drive(double leftY, double leftX, double rightX, double d, boolean leftBump) {
        // Calculate motor power
        double lfp = leftY + leftX + rightX / d;
        double rfp = leftY - leftX - rightX / d;
        double lbp = leftY - leftX + rightX / d;
        double rbp = leftY + leftX - rightX / d;

        // Var is multiplied by the power amount input, so >1 means less power, and 1 means it stays the same
        double powerReductionFactor = 1;
        if (leftBump) {
            powerReductionFactor = 0.5;
        }

        // Set motor power
        leftFront.setPower(powerReductionFactor*lfp);
        rightFront.setPower(powerReductionFactor*rfp);
        leftBack.setPower(powerReductionFactor*lbp);
        rightBack.setPower(powerReductionFactor*rbp);

        // Telemetry
//        telemetry.addData("rightFront", rightFront.getDirection());
//        telemetry.addData("leftFront", leftFront.getDirection());
//        telemetry.addData("rightBack", rightBack.getDirection());
//        telemetry.addData("leftBack", leftBack.getDirection());
//        telemetry.addData("Power Reduction Factor", powerReductionFactor);
    }
}
