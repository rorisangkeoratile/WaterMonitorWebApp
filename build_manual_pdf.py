from pathlib import Path
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import LETTER
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.units import inch
from reportlab.platypus import (
    SimpleDocTemplate,
    Paragraph,
    Spacer,
    Table,
    TableStyle,
    Image,
    PageBreak,
    KeepTogether,
    Preformatted,
)


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "SmartJojo_Water_Monitor_System_Manual.pdf"
ERD = ROOT / "SMARTJOJO_ERD_PRINTABLE.png"


def styles():
    base = getSampleStyleSheet()
    base["Title"].fontName = "Helvetica-Bold"
    base["Title"].fontSize = 22
    base["Title"].leading = 27
    base["Title"].textColor = colors.HexColor("#1F4D78")
    base["Title"].alignment = TA_CENTER
    base["Heading1"].fontName = "Helvetica-Bold"
    base["Heading1"].fontSize = 15
    base["Heading1"].leading = 19
    base["Heading1"].spaceBefore = 14
    base["Heading1"].spaceAfter = 7
    base["Heading1"].textColor = colors.HexColor("#2E74B5")
    base["Heading2"].fontName = "Helvetica-Bold"
    base["Heading2"].fontSize = 12
    base["Heading2"].leading = 15
    base["Heading2"].spaceBefore = 10
    base["Heading2"].spaceAfter = 5
    base["Heading2"].textColor = colors.HexColor("#1F4D78")
    base["BodyText"].fontName = "Helvetica"
    base["BodyText"].fontSize = 9.5
    base["BodyText"].leading = 12.5
    base["BodyText"].spaceAfter = 6
    base.add(ParagraphStyle("Subtitle", parent=base["BodyText"], alignment=TA_CENTER, textColor=colors.HexColor("#555555")))
    base.add(ParagraphStyle("Small", parent=base["BodyText"], fontSize=8, leading=10))
    base.add(ParagraphStyle("CodeBlock", parent=base["Code"], fontName="Courier", fontSize=7.5, leading=9, backColor=colors.HexColor("#F2F4F7"), borderPadding=5))
    return base


S = styles()


def p(text, style="BodyText"):
    return Paragraph(text, S[style])


def bullets(items):
    flow = []
    for item in items:
        flow.append(Paragraph(f"• {item}", S["BodyText"]))
    return flow


def steps(items):
    flow = []
    for idx, item in enumerate(items, 1):
        flow.append(Paragraph(f"{idx}. {item}", S["BodyText"]))
    return flow


def table(headers, rows, widths):
    data = [[Paragraph(h, S["Small"]) for h in headers]]
    for row in rows:
        data.append([Paragraph(str(c), S["Small"]) for c in row])
    t = Table(data, colWidths=widths, repeatRows=1, hAlign="LEFT")
    t.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#E8EEF5")),
                ("TEXTCOLOR", (0, 0), (-1, 0), colors.HexColor("#0B2545")),
                ("FONTNAME", (0, 0), (-1, 0), "Helvetica-Bold"),
                ("GRID", (0, 0), (-1, -1), 0.4, colors.HexColor("#9AAEC4")),
                ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
                ("LEFTPADDING", (0, 0), (-1, -1), 5),
                ("RIGHTPADDING", (0, 0), (-1, -1), 5),
                ("TOPPADDING", (0, 0), (-1, -1), 4),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 4),
            ]
        )
    )
    return [t, Spacer(1, 8)]


def footer(canvas, doc):
    canvas.saveState()
    canvas.setFont("Helvetica", 8)
    canvas.setFillColor(colors.HexColor("#555555"))
    canvas.drawString(inch, 0.55 * inch, "SmartJojo Water Monitor System Manual")
    canvas.drawRightString(7.5 * inch, 0.55 * inch, f"Page {doc.page}")
    canvas.restoreState()


def build():
    doc = SimpleDocTemplate(
        str(OUT),
        pagesize=LETTER,
        rightMargin=inch,
        leftMargin=inch,
        topMargin=inch,
        bottomMargin=0.85 * inch,
    )
    story = []
    story.append(p("SmartJojo Water Monitor System Manual", "Title"))
    story.append(p("Arduino, NetBeans, Database Connection, Deployment, and System Operation", "Subtitle"))
    story.append(Spacer(1, 14))
    story += table(
        ["Item", "Details"],
        [
            ["Project", "WaterMonitorWebAppV1 / SmartJojo water monitoring system"],
            ["Platform", "Java EE web application created in NetBeans and deployed to GlassFish"],
            ["Persistence", "JPA / EclipseLink using JNDI data source jdbc/smartjojo"],
            ["Hardware input", "Arduino/ESP Wi-Fi device sends combined tank readings by HTTP GET or POST"],
            ["Main endpoint", "/SensorReadingServlet.do?tankId=1&type=combined&distance=32&tdsValue=180&quality=GOOD"],
        ],
        [1.45 * inch, 5.05 * inch],
    )

    story.append(p("1. Purpose of This Manual", "Heading1"))
    story.append(p("This manual explains how the SmartJojo water monitoring system is connected from start to finish. It is written for a person who does not know the system yet and needs to install it, connect the database, send Arduino readings, and understand how the web application works."))
    story += bullets([
        "The Arduino side measures tank distance and water quality, then sends readings to the web system.",
        "The NetBeans/GlassFish side receives the reading, saves it in the database, and updates dashboards.",
        "The database stores users, tanks, sensor readings, alerts, notifications, maintenance logs, history, and predictions.",
        "Admins manage users and tanks, technicians manage maintenance, and students view assigned tank information.",
    ])

    story.append(p("2. System Overview", "Heading1"))
    story += table(
        ["Layer", "Main responsibility", "Project evidence"],
        [
            ["Hardware", "Measures tank water level and quality.", "Arduino or ESP Wi-Fi board plus ultrasonic and TDS sensors."],
            ["Web UI", "Provides login pages, dashboards, tank screens, alerts, analytics, and maintenance screens.", "JSP files in the web folder."],
            ["Controller layer", "Receives forms and sensor requests.", "Servlets in za.ac.tut.web."],
            ["Business layer", "Applies rules such as level status, alerts, and notifications.", "EJB facades and services in za.ac.tut.bl."],
            ["Data layer", "Maps Java objects to database tables.", "JPA entities and persistence.xml."],
        ],
        [1.0 * inch, 3.15 * inch, 2.35 * inch],
    )

    story.append(p("3. Required Software and Hardware", "Heading1"))
    story += bullets([
        "NetBeans IDE with Java Web / Enterprise support.",
        "JDK 8 or compatible Java version for the NetBeans project settings.",
        "GlassFish Server, because the project uses Java EE 7 web features, EJBs, and JTA.",
        "A relational database supported by the JDBC driver configured in GlassFish. The project expects jdbc/smartjojo.",
        "Arduino IDE for programming the microcontroller.",
        "Arduino Uno plus Wi-Fi module, or ESP8266/ESP32 with Wi-Fi built in.",
        "HC-SR04 ultrasonic sensor, TDS sensor, jumper wires, breadboard, and power supply.",
    ])

    story.append(p("4. Project Structure", "Heading1"))
    story += table(
        ["Path", "Meaning"],
        [
            ["src/java/za/ac/tut/entities", "JPA entity classes such as User, Student, Technician, Tank, Sensor, Alert, and Maintenance."],
            ["src/java/za/ac/tut/bl", "EJB facade and service classes used for database operations and business rules."],
            ["src/java/za/ac/tut/web", "Servlet controllers for login, CRUD screens, sensor readings, analytics, alerts, and notifications."],
            ["src/conf/persistence.xml", "Persistence unit WaterMonitorWebAppV1PU. It connects to jdbc/smartjojo."],
            ["web", "JSP pages, CSS, JavaScript, images, and WEB-INF configuration."],
            ["dist/WaterMonitorWebAppV1.war", "Built web archive that can be deployed to GlassFish."],
            ["SMARTJOJO_CORRECTED_ERD.md / PNG / PDF", "Database relationship diagram documentation."],
        ],
        [2.0 * inch, 4.5 * inch],
    )

    story.append(PageBreak())
    story.append(p("5. Database Design", "Heading1"))
    story.append(p("The database follows the ERD included with the project. Users are stored in a common USERS table and specialized into ADMIN, STUDENT, and TECHNICIAN records. Tanks have many sensor readings. Readings can create alerts, and alerts can create notifications for administrators."))
    if ERD.exists():
        story.append(Image(str(ERD), width=6.2 * inch, height=4.15 * inch))
        story.append(Spacer(1, 8))
    story += table(
        ["Table/entity", "Stores"],
        [
            ["USERS", "Full name, identity number, email, cell number, password, and role type."],
            ["ADMIN / STUDENT / TECHNICIAN", "Role-specific identifiers such as staff number, student number, and technician ID."],
            ["TANK", "Tank name, capacity, location, and availability."],
            ["SENSOR", "Tank reading time, measured distance, level status, quality, and TDS value."],
            ["WATER_LEVEL_SENSOR / WATER_QUALITY_SENSOR", "Joined child records for level and quality details."],
            ["ALERT / NOTIFICATION", "Warnings and messages generated from sensor readings."],
            ["MAINTENANCE", "Fault, service, date, invoice amount, assigned technician, and tank."],
            ["HISTORY / PREDICTION", "Analytics and predicted water level records."],
        ],
        [2.3 * inch, 4.2 * inch],
    )

    story.append(p("6. Creating the Database Connection", "Heading1"))
    story.append(p("The application does not hard-code database credentials in Java code. It uses a GlassFish JNDI data source."))
    story += steps([
        "Create a database named smartjojo, or use the name agreed by the team.",
        "Load or create the tables according to the ERD. EclipseLink DDL generation is set to none, so the tables must already exist.",
        "Add the database JDBC driver to GlassFish.",
        "Open the GlassFish Admin Console, usually http://localhost:4848.",
        "Create a JDBC Connection Pool using the database driver, database name, host, port, username, and password.",
        "Ping the connection pool.",
        "Create a JDBC Resource with the exact JNDI name jdbc/smartjojo.",
        "Restart GlassFish if the driver or pool was newly added.",
    ])
    story.append(p("Important persistence.xml setting:", "Heading2"))
    story.append(Preformatted("<jta-data-source>jdbc/smartjojo</jta-data-source>", S["CodeBlock"]))

    story.append(p("7. Opening and Running the Project in NetBeans", "Heading1"))
    story += steps([
        "Open NetBeans.",
        "Choose File > Open Project and select the WaterMonitorWebAppV1 folder.",
        "Check that GlassFish is registered under Services > Servers.",
        "Right-click the project and open Properties.",
        "Under Run, select GlassFish as the server.",
        "Clean and Build the project. The WAR output is dist/WaterMonitorWebAppV1.war.",
        "Deploy or Run the project. The default welcome page is login.jsp.",
        "Open the deployed URL, usually http://localhost:8080/WaterMonitorWebAppV1/.",
    ])

    story.append(p("8. Login and User Roles", "Heading1"))
    story += table(
        ["Role", "Login identifier", "Main screens and actions"],
        [
            ["Student", "Student number and password", "Student dashboard and assigned tank information."],
            ["Admin", "Admin key / staff number and password", "Admin dashboard, users, tanks, alerts, notifications, analytics, and management tasks."],
            ["Technician", "Technician ID and password", "Technician dashboard, tank list, assigned maintenance, and service records."],
        ],
        [1.0 * inch, 1.75 * inch, 3.75 * inch],
    )
    story.append(p("The login servlet verifies the role-specific identifier and password. If a stored password is still in an older plain format, the system upgrades it to a hashed password after a successful login."))

    story.append(p("9. Arduino and Sensor Connection", "Heading1"))
    story.append(p("The physical device measures the distance from the ultrasonic sensor to the water surface and the TDS value used to classify water quality. The Arduino or ESP board sends both values as one combined reading."))
    story += table(
        ["Component", "Purpose", "Typical connection"],
        [
            ["HC-SR04 ultrasonic sensor", "Measures distance from sensor to water surface.", "VCC to 5V, GND to GND, TRIG to digital pin, ECHO to digital input. Use level shifting if the board is 3.3V."],
            ["TDS sensor", "Measures dissolved solids for water quality.", "Analog output to an analog input pin, with VCC/GND according to the module requirements."],
            ["ESP8266/ESP32 or Wi-Fi module", "Connects to Wi-Fi and sends HTTP requests.", "Connect to the same network as the GlassFish server."],
            ["Power supply", "Keeps the device stable.", "Use a stable USB or regulated supply."],
        ],
        [1.55 * inch, 2.05 * inch, 2.9 * inch],
    )
    story.append(p("Server request format:", "Heading2"))
    story.append(Preformatted("GET http://SERVER_IP:8080/WaterMonitorWebAppV1/SensorReadingServlet.do?tankId=1&type=combined&distance=32.5&tdsValue=180&quality=GOOD", S["CodeBlock"]))
    story += table(
        ["Parameter", "Required", "Meaning"],
        [
            ["tankId", "Yes", "Database ID of the tank being measured."],
            ["type", "Yes", "Use combined or reading. Separate level/quality submissions are rejected."],
            ["distance", "Yes", "Measured distance in centimeters."],
            ["tdsValue or tds", "Yes", "TDS reading value."],
            ["quality", "Yes", "Quality label such as GOOD, FAIR, or POOR. POOR creates a quality alert."],
        ],
        [1.35 * inch, 0.9 * inch, 4.25 * inch],
    )

    story.append(p("10. Example Arduino/ESP Sending Logic", "Heading1"))
    story.append(Preformatted("""// Pseudocode / ESP-style structure
const char* ssid = "YOUR_WIFI";
const char* password = "YOUR_PASSWORD";
const char* server = "192.168.1.10";  // computer running GlassFish
int tankId = 1;

void loop() {
  float distance = readUltrasonicDistanceCm();
  float tdsValue = readTdsValue();
  String quality = classifyQuality(tdsValue); // GOOD, FAIR, or POOR
  String url = "/WaterMonitorWebAppV1/SensorReadingServlet.do?tankId=" + String(tankId)
             + "&type=combined&distance=" + String(distance)
             + "&tdsValue=" + String(tdsValue)
             + "&quality=" + quality;
  sendHttpGet(server, 8080, url);
  delay(10000);
}""", S["CodeBlock"]))
    story.append(p("Use the computer IP address, not localhost, in the Arduino code. To the Arduino, localhost means the Arduino itself, not the laptop running GlassFish."))

    story.append(p("11. What Happens When a Reading Arrives", "Heading1"))
    story += steps([
        "The Arduino sends a GET or POST request to SensorReadingServlet.do.",
        "The servlet checks tankId and type.",
        "The servlet finds the tank in the database. If the tank does not exist, it returns 404 Tank not found.",
        "The servlet reads distance, quality, and tdsValue.",
        "SensorFacade.determineStatus converts the distance to a level status.",
        "The system saves a WaterQualitySensor record and inserts a WaterLevelSensor child record.",
        "AlertService evaluates whether the level status changed from the previous reading.",
        "If the level changed, the system creates a LOW_LEVEL, HIGH_LEVEL, MEDIUM_LEVEL, or LEVEL_OUT_OF_RANGE alert.",
        "If quality is POOR, the system creates a POOR_QUALITY alert.",
        "Notifications are generated for admin users.",
        "Dashboards and tank detail pages can now show the latest reading.",
    ])
    story += table(
        ["Distance range", "Status"],
        [
            ["20 cm to less than 30 cm", "FULL"],
            ["30 cm to less than 40 cm", "MEDIUM"],
            ["40 cm to 55 cm", "LOW"],
            ["Below 20 cm or above 55 cm", "CRITICAL / OUT OF RANGE"],
        ],
        [2.5 * inch, 4.0 * inch],
    )

    story.append(p("12. Dashboard and Web Features", "Heading1"))
    story += table(
        ["Feature", "How it works"],
        [
            ["Tank list", "Admins and technicians can view tanks. The servlet also fetches each tank's latest water-level reading."],
            ["Tank details", "Shows tank information and related readings."],
            ["Live tank data", "TankLevelDataServlet.do returns JSON with distance, level percentage, status, and reading time."],
            ["Alerts", "Created when level status changes or quality is poor."],
            ["Notifications", "Generated from alerts and assigned to admin users."],
            ["Maintenance", "Technicians record services, faults, dates, invoices, and tank assignments."],
            ["Analytics", "Uses stored readings/history to report system-level information."],
            ["Recovery", "Forgot password and forgot identifier flows help users recover access details."],
        ],
        [1.55 * inch, 4.95 * inch],
    )

    story.append(p("13. End-to-End Test Procedure", "Heading1"))
    story += steps([
        "Start the database server.",
        "Start GlassFish.",
        "Confirm the jdbc/smartjojo resource pings successfully in the GlassFish console.",
        "Deploy WaterMonitorWebAppV1 from NetBeans or deploy dist/WaterMonitorWebAppV1.war.",
        "Open the login page and sign in as an admin.",
        "Create at least one tank and note its database ID.",
        "From a browser, test the sensor endpoint with a sample URL using that tank ID.",
        "Confirm the response is {\"status\":\"ok\"}.",
        "Open the tank list or tank details page and confirm the latest level is displayed.",
        "Send a second reading in a different distance range and confirm that an alert is created.",
        "Send a reading with quality=POOR and confirm that a POOR_QUALITY alert appears.",
        "Connect the Arduino/ESP board and confirm that the same readings arrive automatically.",
    ])

    story.append(p("14. Troubleshooting", "Heading1"))
    story += table(
        ["Problem", "Likely cause", "Fix"],
        [
            ["HTTP 400 Missing tankId or type", "Arduino URL is incomplete.", "Send tankId and type=combined."],
            ["HTTP 400 Missing distance or tdsValue", "Sensor code did not include all reading values.", "Include distance, quality, and tdsValue or tds."],
            ["HTTP 404 Tank not found", "The tankId does not exist.", "Create the tank first or use the correct tank ID."],
            ["HTTP 500 from servlet", "Database/JPA error or table mismatch.", "Check GlassFish logs and confirm tables match the ERD."],
            ["Deployment fails", "Missing jdbc/smartjojo, driver, or server setup.", "Create and ping the JDBC resource before deploying."],
            ["Arduino cannot connect", "Wrong server IP, firewall, Wi-Fi isolation, or using localhost.", "Use the laptop IP address and allow port 8080."],
            ["No alert created", "Status did not change from previous reading.", "Level alerts are created when the status changes."],
        ],
        [1.65 * inch, 2.25 * inch, 2.6 * inch],
    )

    story.append(p("15. Handover Checklist", "Heading1"))
    story += bullets([
        "Database is created and populated with at least one admin user and one tank.",
        "GlassFish JDBC pool pings successfully.",
        "JNDI resource is exactly jdbc/smartjojo.",
        "Project deploys without errors.",
        "Login works for the intended roles.",
        "Manual browser test of SensorReadingServlet.do returns status ok.",
        "Arduino/ESP uses the server IP address and the correct tankId.",
        "Tank dashboard updates after a new reading.",
        "Alerts and notifications appear for level changes and POOR quality.",
    ])

    story.append(p("16. Short Technical Summary", "Heading1"))
    story.append(p("SmartJojo is a Java EE water monitoring web application. It is deployed from NetBeans to GlassFish and uses JPA/EclipseLink with the persistence unit WaterMonitorWebAppV1PU. The database connection is supplied by the GlassFish JNDI resource jdbc/smartjojo. The Arduino/ESP device sends combined sensor readings to SensorReadingServlet.do. Each reading is saved against a tank, classified into a water-level status, checked for poor quality, and used to create alerts and notifications. Users then view and manage this information through role-specific JSP dashboards."))

    doc.build(story, onFirstPage=footer, onLaterPages=footer)
    print(OUT)


if __name__ == "__main__":
    build()
