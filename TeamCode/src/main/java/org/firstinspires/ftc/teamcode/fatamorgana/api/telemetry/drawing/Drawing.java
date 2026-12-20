
package org.firstinspires.ftc.teamcode.fatamorgana.api.telemetry.drawing;

import com.bylazar.field.PanelsField;
import com.bylazar.field.Style;
import com.bylazar.field.FieldManager;

import org.firstinspires.ftc.teamcode.fatamorgana.impl.robot.yuri.YuriConstants;

public class Drawing {

    private final FieldManager panelsField =
            PanelsField.INSTANCE.getField();

    public Drawing() {
        panelsField.setOffsets(
                PanelsField.INSTANCE.getPresets().getPEDRO_PATHING()
        );
    }

    public void drawRobot(double x, double y, double heading) {
        double cos = Math.cos(heading);
        double sin = Math.sin(heading);

        double halfLength = 35.5 * YuriConstants.cmToInches / 2.0;
        double halfWidth = 26.4 * YuriConstants.cmToInches / 2.0;

        // Robot corners relative to center
        double[][] corners = {
                { halfLength,  halfWidth },
                { halfLength, -halfWidth },
                {-halfLength, -halfWidth },
                {-halfLength,  halfWidth }
        };

        // Rotate and translate corners
        double[][] points = new double[4][2];

        for (int i = 0; i < 4; i++) {
            double localX = corners[i][0];
            double localY = corners[i][1];

            points[i][0] = x + localX * cos - localY * sin;
            points[i][1] = y + localX * sin + localY * cos;
        }

        // Draw robot outline
        panelsField.setStyle(
                new Style("transparent", "red", 2.0)
        );

        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;

            panelsField.moveCursor(
                    points[i][0],
                    points[i][1]
            );

            panelsField.line(
                    points[next][0],
                    points[next][1]
            );
        }

        // Draw heading indicator
        panelsField.setStyle("red", "red", 2.0);

        panelsField.moveCursor(x, y);

        panelsField.line(
                x + halfLength * cos,
                y + halfLength * sin
        );
    }

    public void drawTarget(double x, double y){
        panelsField.line(x, y);
    }

    public void update() {
        panelsField.update();
    }
}
