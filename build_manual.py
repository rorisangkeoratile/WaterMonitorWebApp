from pathlib import Path
from docx import Document
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_CELL_VERTICAL_ALIGNMENT
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn


ROOT = Path(__file__).resolve().parent
OUT = ROOT / "SmartJojo_Water_Monitor_System_Manual.docx"
ERD = ROOT / "SMARTJOJO_ERD_PRINTABLE.png"


BLUE = RGBColor(46, 116, 181)
DARK_BLUE = RGBColor(31, 77, 120)
MUTED = RGBColor(90, 90, 90)
LIGHT_BLUE = "E8EEF5"
LIGHT_GRAY = "F2F4F7"


def set_cell_shading(cell, fill):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = tc_pr.find(qn("w:shd"))
    if shd is None:
        shd = OxmlElement("w:shd")
        tc_pr.append(shd)
    shd.set(qn("w:fill"), fill)


def set_cell_margins(cell, top=80, start=120, bottom=80, end=120):
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_mar = tc_pr.first_child_found_in("w:tcMar")
    if tc_mar is None:
        tc_mar = OxmlElement("w:tcMar")
        tc_pr.append(tc_mar)
    for m, v in [("top", top), ("start", start), ("bottom", bottom), ("end", end)]:
        node = tc_mar.find(qn(f"w:{m}"))
        if node is None:
            node = OxmlElement(f"w:{m}")
            tc_mar.append(node)
        node.set(qn("w:w"), str(v))
        node.set(qn("w:type"), "dxa")


def set_table_width(table, widths):
    table.alignment = WD_TABLE_ALIGNMENT.LEFT
    tbl = table._tbl
    tbl_pr = tbl.tblPr
    tbl_w = tbl_pr.find(qn("w:tblW"))
    if tbl_w is None:
        tbl_w = OxmlElement("w:tblW")
        tbl_pr.append(tbl_w)
    tbl_w.set(qn("w:type"), "dxa")
    tbl_w.set(qn("w:w"), str(sum(widths)))
    tbl_ind = tbl_pr.find(qn("w:tblInd"))
    if tbl_ind is None:
        tbl_ind = OxmlElement("w:tblInd")
        tbl_pr.append(tbl_ind)
    tbl_ind.set(qn("w:type"), "dxa")
    tbl_ind.set(qn("w:w"), "120")

    tbl_grid = tbl.tblGrid
    if tbl_grid is None:
        tbl_grid = OxmlElement("w:tblGrid")
        tbl.insert(0, tbl_grid)
    for child in list(tbl_grid):
        tbl_grid.remove(child)
    for width in widths:
        grid_col = OxmlElement("w:gridCol")
        grid_col.set(qn("w:w"), str(width))
        tbl_grid.append(grid_col)

    for row in table.rows:
        for idx, cell in enumerate(row.cells):
            tc_pr = cell._tc.get_or_add_tcPr()
            tc_w = tc_pr.find(qn("w:tcW"))
            if tc_w is None:
                tc_w = OxmlElement("w:tcW")
                tc_pr.append(tc_w)
            tc_w.set(qn("w:type"), "dxa")
            tc_w.set(qn("w:w"), str(widths[idx]))
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            set_cell_margins(cell)


def add_page_number(paragraph):
    paragraph.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run = paragraph.add_run()
    fld = OxmlElement("w:fldSimple")
    fld.set(qn("w:instr"), "PAGE")
    run._r.append(fld)


def add_paragraph(doc, text="", style=None, bold_label=None):
    p = doc.add_paragraph(style=style)
    if bold_label:
        r = p.add_run(bold_label)
        r.bold = True
        p.add_run(text)
    else:
        p.add_run(text)
    return p


def add_bullets(doc, items):
    for item in items:
        doc.add_paragraph(item, style="List Bullet")


def add_steps(doc, items):
    for item in items:
        doc.add_paragraph(item, style="List Number")


def add_table(doc, headers, rows, widths, header_fill=LIGHT_BLUE):
    table = doc.add_table(rows=1, cols=len(headers))
    table.style = "Table Grid"
    hdr = table.rows[0].cells
    for i, h in enumerate(headers):
        hdr[i].text = h
        set_cell_shading(hdr[i], header_fill)
        for p in hdr[i].paragraphs:
            for r in p.runs:
                r.bold = True
                r.font.size = Pt(9)
    for row in rows:
        cells = table.add_row().cells
        for i, value in enumerate(row):
            cells[i].text = str(value)
            for p in cells[i].paragraphs:
                for r in p.runs:
                    r.font.size = Pt(9)
    set_table_width(table, widths)
    doc.add_paragraph()
    return table


def add_code_block(doc, text):
    for line in text.strip().splitlines():
        p = doc.add_paragraph()
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(line)
        run.font.name = "Consolas"
        run._element.rPr.rFonts.set(qn("w:eastAsia"), "Consolas")
        run.font.size = Pt(8.5)
    doc.add_paragraph()


def build():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Inches(8.5)
    section.page_height = Inches(11)
    for side in ("top_margin", "right_margin", "bottom_margin", "left_margin"):
        setattr(section, side, Inches(1))
    section.header_distance = Inches(0.492)
    section.footer_distance = Inches(0.492)

    styles = doc.styles
    normal = styles["Normal"]
    normal.font.name = "Calibri"
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "Calibri")
    normal.font.size = Pt(11)
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.line_spacing = 1.25

    for name, size, color, before, after in [
        ("Heading 1", 16, BLUE, 18, 10),
        ("Heading 2", 13, BLUE, 14, 7),
        ("Heading 3", 12, DARK_BLUE, 10, 5),
    ]:
        st = styles[name]
        st.font.name = "Calibri"
        st._element.rPr.rFonts.set(qn("w:eastAsia"), "Calibri")
        st.font.size = Pt(size)
        st.font.color.rgb = color
        st.font.bold = True
        st.paragraph_format.space_before = Pt(before)
        st.paragraph_format.space_after = Pt(after)

    footer = section.footer.paragraphs[0]
    footer.add_run("SmartJojo Water Monitor System Manual | Page ")
    add_page_number(footer)

    title = doc.add_paragraph()
    title.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = title.add_run("SmartJojo Water Monitor System Manual")
    r.bold = True
    r.font.size = Pt(24)
    r.font.color.rgb = DARK_BLUE

    subtitle = doc.add_paragraph()
    subtitle.alignment = WD_ALIGN_PARAGRAPH.CENTER
    s = subtitle.add_run("Arduino, NetBeans, Database Connection, Deployment, and System Operation")
    s.font.size = Pt(12)
    s.font.color.rgb = MUTED
    doc.add_paragraph()

    add_table(
        doc,
        ["Item", "Details"],
        [
            ["Project", "WaterMonitorWebAppV1 / SmartJojo water monitoring system"],
            ["Platform", "Java EE web application created in NetBeans and deployed to GlassFish"],
            ["Persistence", "JPA / EclipseLink using JNDI data source jdbc/smartjojo"],
            ["Hardware input", "Arduino/ESP Wi-Fi device sends combined tank readings by HTTP GET or POST"],
            ["Main endpoint", "/SensorReadingServlet.do?tankId=1&type=combined&distance=32&tdsValue=180&quality=GOOD"],
        ],
        [2100, 7260],
    )

    doc.add_heading("1. Purpose of This Manual", level=1)
    add_paragraph(
        doc,
        "This manual explains how the SmartJojo water monitoring system is connected from start to finish. "
        "It is written for a person who does not know the system yet and needs to install it, connect the database, "
        "send Arduino readings, and understand how the web application works."
    )
    add_bullets(
        doc,
        [
            "The Arduino side measures tank distance and water quality, then sends readings to the web system.",
            "The NetBeans/GlassFish side receives the reading, saves it in the database, and updates dashboards.",
            "The database stores users, tanks, sensor readings, alerts, notifications, maintenance logs, history, and predictions.",
            "Admins manage users and tanks, technicians manage maintenance, and students view assigned tank information.",
        ],
    )

    doc.add_heading("2. System Overview", level=1)
    add_table(
        doc,
        ["Layer", "Main responsibility", "Project evidence"],
        [
            ["Hardware", "Measures tank water level and quality.", "Arduino or ESP Wi-Fi board plus ultrasonic and TDS sensors."],
            ["Web UI", "Provides login pages, dashboards, tank screens, alerts, analytics, and maintenance screens.", "JSP files in the web folder."],
            ["Controller layer", "Receives form submissions and sensor requests.", "Servlets in za.ac.tut.web."],
            ["Business layer", "Applies rules such as level status, alerts, and notifications.", "EJB facades and services in za.ac.tut.bl."],
            ["Data layer", "Maps Java objects to database tables.", "JPA entities in za.ac.tut.entities and persistence.xml."],
        ],
        [1500, 4300, 3560],
    )

    doc.add_heading("3. Required Software and Hardware", level=1)
    add_bullets(
        doc,
        [
            "NetBeans IDE with Java Web / Enterprise support.",
            "JDK 8 or compatible Java version for the NetBeans project settings.",
            "GlassFish Server, because the project uses Java EE 7 web features, EJBs, and JTA.",
            "A relational database supported by the JDBC driver configured in GlassFish. The project expects the JNDI name jdbc/smartjojo.",
            "Arduino IDE for programming the microcontroller.",
            "Arduino Uno plus Wi-Fi module, or an ESP8266/ESP32 board with Wi-Fi built in.",
            "HC-SR04 ultrasonic sensor for level/distance, TDS sensor for water quality, jumper wires, breadboard, and power supply.",
        ],
    )

    doc.add_heading("4. Project Structure", level=1)
    add_table(
        doc,
        ["Path", "Meaning"],
        [
            ["src/java/za/ac/tut/entities", "JPA entity classes such as User, Student, Technician, Tank, Sensor, Alert, and Maintenance."],
            ["src/java/za/ac/tut/bl", "EJB facade and service classes used for database operations and business rules."],
            ["src/java/za/ac/tut/web", "Servlet controllers for login, CRUD screens, sensor readings, analytics, alerts, and notifications."],
            ["src/conf/persistence.xml", "Persistence unit named WaterMonitorWebAppV1PU. It connects to jdbc/smartjojo."],
            ["web", "JSP pages, CSS, JavaScript, images, and WEB-INF configuration."],
            ["dist/WaterMonitorWebAppV1.war", "Built web archive that can be deployed to GlassFish."],
            ["SMARTJOJO_CORRECTED_ERD.md / PNG / PDF", "Database relationship diagram documentation."],
        ],
        [3100, 6260],
    )

    doc.add_heading("5. Database Design", level=1)
    add_paragraph(
        doc,
        "The database follows the ERD included with the project. Users are stored in a common USERS table and specialized into "
        "ADMIN, STUDENT, and TECHNICIAN records. Tanks have many sensor readings. Readings can create alerts, and alerts can "
        "create notifications for administrators."
    )
    if ERD.exists():
        doc.add_picture(str(ERD), width=Inches(6.2))
        doc.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_table(
        doc,
        ["Table/entity", "Stores"],
        [
            ["USERS", "Full name, identity number, email, cell number, password, and role type."],
            ["ADMIN / STUDENT / TECHNICIAN", "Role-specific identifiers such as staff number, student number, and technician ID."],
            ["TANK", "Tank name, capacity, location, and availability."],
            ["SENSOR", "Tank reading time, measured distance, level status, quality, and TDS value."],
            ["WATER_LEVEL_SENSOR / WATER_QUALITY_SENSOR", "Joined child records for level and quality details."],
            ["ALERT", "Level or quality warning generated from a sensor reading."],
            ["NOTIFICATION", "Message generated from an alert and delivered to users."],
            ["MAINTENANCE", "Fault, service, date, invoice amount, assigned technician, and tank."],
            ["HISTORY / PREDICTION", "Analytics and predicted water level records."],
        ],
        [2500, 6860],
    )

    doc.add_heading("6. Creating the Database Connection", level=1)
    add_paragraph(doc, "The application does not hard-code database credentials in Java code. It uses a GlassFish JNDI data source.")
    add_steps(
        doc,
        [
            "Create a database named smartjojo, or use the name agreed by the team.",
            "Load or create the tables according to the ERD. The project has EclipseLink DDL generation set to none, so the tables must already exist.",
            "Copy the database JDBC driver, for example MySQL Connector/J or Derby driver, into the GlassFish library location or add it through the GlassFish admin console.",
            "Open the GlassFish Admin Console, usually at http://localhost:4848.",
            "Create a JDBC Connection Pool using the database driver, database name, host, port, username, and password.",
            "Ping the connection pool. If ping fails, fix the database URL, credentials, driver, or database service first.",
            "Create a JDBC Resource with the exact JNDI name jdbc/smartjojo.",
            "Restart GlassFish if the driver or pool was newly added.",
        ],
    )
    add_paragraph(
        doc,
        "The connection name must match this line in src/conf/persistence.xml: ",
        bold_label="Important: ",
    )
    add_code_block(doc, "<jta-data-source>jdbc/smartjojo</jta-data-source>")

    doc.add_heading("7. Opening and Running the Project in NetBeans", level=1)
    add_steps(
        doc,
        [
            "Open NetBeans.",
            "Choose File > Open Project and select the WaterMonitorWebAppV1 folder.",
            "Check that GlassFish is registered under Services > Servers.",
            "Right-click the project and open Properties.",
            "Under Run, select GlassFish as the server.",
            "Clean and Build the project. The WAR output is dist/WaterMonitorWebAppV1.war.",
            "Deploy or Run the project. The default welcome page is login.jsp.",
            "Open the browser at the deployed context URL, usually http://localhost:8080/WaterMonitorWebAppV1/.",
        ],
    )
    add_paragraph(
        doc,
        "If deployment fails because EJBs or JPA cannot start, check the GlassFish server log first. Most startup failures are caused by a missing jdbc/smartjojo resource, wrong database credentials, or missing database tables."
    )

    doc.add_heading("8. Login and User Roles", level=1)
    add_table(
        doc,
        ["Role", "Login identifier", "Main screens and actions"],
        [
            ["Student", "Student number and password", "Student dashboard and assigned tank information."],
            ["Admin", "Admin key / staff number and password", "Admin dashboard, users, tanks, alerts, notifications, analytics, and management tasks."],
            ["Technician", "Technician ID and password", "Technician dashboard, tank list, assigned maintenance, and service records."],
        ],
        [1600, 2500, 5260],
    )
    add_paragraph(
        doc,
        "The login servlet verifies the role-specific identifier and password. If a stored password is still in an older plain format, the system upgrades it to a hashed password after a successful login."
    )

    doc.add_heading("9. Arduino and Sensor Connection", level=1)
    add_paragraph(
        doc,
        "The physical device measures two things: the distance from the ultrasonic sensor to the water surface, and the TDS value used to classify water quality. The Arduino or ESP board sends both values as one combined reading."
    )
    add_table(
        doc,
        ["Component", "Purpose", "Typical connection"],
        [
            ["HC-SR04 ultrasonic sensor", "Measures distance from sensor to water surface.", "VCC to 5V, GND to GND, TRIG to a digital pin, ECHO to a digital input. Use level shifting if the board is 3.3V."],
            ["TDS sensor", "Measures dissolved solids for water quality.", "VCC and GND to sensor requirements, analog output to an analog input pin."],
            ["ESP8266/ESP32 or Wi-Fi module", "Connects to Wi-Fi and sends HTTP requests.", "Connect to Wi-Fi network that can reach the GlassFish server."],
            ["Power supply", "Keeps the device stable.", "Use a stable USB or regulated supply. Avoid powering pumps or high-current devices directly from the microcontroller."],
        ],
        [2100, 2900, 4360],
    )
    add_paragraph(doc, "The server request format is:")
    add_code_block(
        doc,
        "GET http://SERVER_IP:8080/WaterMonitorWebAppV1/SensorReadingServlet.do?"
        "tankId=1&type=combined&distance=32.5&tdsValue=180&quality=GOOD",
    )
    add_table(
        doc,
        ["Parameter", "Required", "Meaning"],
        [
            ["tankId", "Yes", "Database ID of the tank being measured."],
            ["type", "Yes", "Use combined or reading. The servlet rejects separate level/quality submissions."],
            ["distance", "Yes", "Measured distance in centimeters."],
            ["tdsValue or tds", "Yes", "TDS reading value."],
            ["quality", "Yes", "Quality label such as GOOD, FAIR, or POOR. POOR creates a quality alert."],
        ],
        [1800, 1300, 6260],
    )

    doc.add_heading("10. Example Arduino/ESP Sending Logic", level=1)
    add_paragraph(
        doc,
        "The exact sketch depends on the board, Wi-Fi library, and sensor calibration. The important part is that the device must build the same HTTP request expected by SensorReadingServlet.do."
    )
    add_code_block(
        doc,
        r'''
// Pseudocode / ESP-style structure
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
}
''',
    )
    add_paragraph(
        doc,
        "Use the computer IP address, not localhost, in the Arduino code. To the Arduino, localhost means the Arduino itself, not the laptop running GlassFish."
    )

    doc.add_heading("11. What Happens When a Reading Arrives", level=1)
    add_steps(
        doc,
        [
            "The Arduino sends a GET or POST request to SensorReadingServlet.do.",
            "The servlet checks tankId and type.",
            "The servlet finds the tank in the database. If the tank does not exist, it returns 404 Tank not found.",
            "The servlet reads distance, quality, and tdsValue.",
            "SensorFacade.determineStatus converts the distance to a level status.",
            "The system saves a WaterQualitySensor record and also inserts a WaterLevelSensor child record.",
            "AlertService evaluates whether the level status changed from the previous reading.",
            "If the level changed, the system creates a LOW_LEVEL, HIGH_LEVEL, MEDIUM_LEVEL, or LEVEL_OUT_OF_RANGE alert.",
            "If quality is POOR, the system creates a POOR_QUALITY alert.",
            "Notifications are generated for admin users.",
            "Dashboards and tank detail pages can now show the latest reading.",
        ],
    )
    add_table(
        doc,
        ["Distance range", "Status"],
        [
            ["20 cm to less than 30 cm", "FULL"],
            ["30 cm to less than 40 cm", "MEDIUM"],
            ["40 cm to 55 cm", "LOW"],
            ["Below 20 cm or above 55 cm", "CRITICAL / OUT OF RANGE"],
        ],
        [3300, 6060],
    )

    doc.add_heading("12. Dashboard and Web Features", level=1)
    add_table(
        doc,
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
        [2200, 7160],
    )

    doc.add_heading("13. End-to-End Test Procedure", level=1)
    add_steps(
        doc,
        [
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
        ],
    )

    doc.add_heading("14. Troubleshooting", level=1)
    add_table(
        doc,
        ["Problem", "Likely cause", "Fix"],
        [
            ["HTTP 400 Missing tankId or type", "Arduino URL is incomplete.", "Send tankId and type=combined."],
            ["HTTP 400 Missing distance or tdsValue", "Sensor code did not include all reading values.", "Include distance, quality, and tdsValue or tds."],
            ["HTTP 404 Tank not found", "The tankId does not exist in the database.", "Create the tank first or use the correct tank ID."],
            ["HTTP 500 from servlet", "Database/JPA error or table mismatch.", "Check GlassFish logs and confirm tables match the ERD."],
            ["Deployment fails", "Missing jdbc/smartjojo, missing driver, or wrong server setup.", "Create and ping the JDBC resource before deploying."],
            ["Arduino cannot connect", "Wrong server IP, firewall, Wi-Fi isolation, or using localhost.", "Use the laptop IP address and allow port 8080 through the firewall."],
            ["No alert created", "Status did not change from previous reading.", "Alerts for level are created when the status changes."],
        ],
        [2100, 3100, 4160],
    )

    doc.add_heading("15. Handover Checklist", level=1)
    add_bullets(
        doc,
        [
            "Database is created and populated with at least one admin user and one tank.",
            "GlassFish JDBC pool pings successfully.",
            "JNDI resource is exactly jdbc/smartjojo.",
            "Project deploys without errors.",
            "Login works for the intended roles.",
            "Manual browser test of SensorReadingServlet.do returns status ok.",
            "Arduino/ESP uses the server IP address and the correct tankId.",
            "Tank dashboard updates after a new reading.",
            "Alerts and notifications appear for level changes and POOR quality.",
        ],
    )

    doc.add_heading("16. Short Technical Summary", level=1)
    add_paragraph(
        doc,
        "SmartJojo is a Java EE water monitoring web application. It is deployed from NetBeans to GlassFish and uses JPA/EclipseLink with the persistence unit WaterMonitorWebAppV1PU. The database connection is supplied by the GlassFish JNDI resource jdbc/smartjojo. The Arduino/ESP device sends combined sensor readings to SensorReadingServlet.do. Each reading is saved against a tank, classified into a water-level status, checked for poor quality, and used to create alerts and notifications. Users then view and manage this information through role-specific JSP dashboards."
    )

    doc.save(OUT)
    print(OUT)


if __name__ == "__main__":
    build()
