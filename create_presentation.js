const pptxgen = require("pptxgenjs");

const pptx = new pptxgen();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "Uganda Christian University";
pptx.subject = "CSC2105 Object Oriented Programming Project";
pptx.title = "Campus Help Desk Queue Manager";
pptx.company = "Faculty of Engineering, Design and Technology";
pptx.lang = "en-US";
pptx.theme = {
  headFontFace: "Aptos Display",
  bodyFontFace: "Aptos",
  lang: "en-US"
};
pptx.defineSlideMaster({
  title: "UCU",
  background: { color: "F7F8FA" },
  objects: [
    { rect: { x: 0, y: 0, w: 13.333, h: 0.12, fill: { color: "9E1B32" }, line: { color: "9E1B32" } } },
    { text: { text: "CSC2105 • Campus Help Desk Queue Manager", options: { x: 0.55, y: 7.12, w: 7.5, h: 0.22, fontFace: "Aptos", fontSize: 8, color: "7A8795", margin: 0 } } },
  ],
  slideNumber: { x: 12.35, y: 7.10, w: 0.4, h: 0.22, fontFace: "Aptos", fontSize: 8, color: "7A8795", align: "right" }
});

const NAVY = "1F3A5F";
const MAROON = "9E1B32";
const WHITE = "FFFFFF";
const DARK = "1F2937";
const GREEN = "157347";
const LIGHT = "E9EEF5";

function title(slide, text, subtitle) {
  slide.addText(text, { x: 0.55, y: 0.38, w: 12.2, h: 0.55, fontSize: 24, bold: true, color: NAVY, margin: 0 });
  slide.addShape(pptx.ShapeType.line, { x: 0.55, y: 1.02, w: 12.2, h: 0, line: { color: MAROON, width: 2 } });
  if (subtitle) slide.addText(subtitle, { x: 0.55, y: 1.12, w: 12.2, h: 0.35, fontSize: 11, color: "62748A", margin: 0 });
}

function bullets(slide, items, x=0.75, y=1.55, w=11.8, fontSize=20) {
  slide.addText(items.map(t => ({ text: t, options: { bullet: { indent: 18 }, breakLine: true } })), {
    x, y, w, h: 5.15, fontSize, color: DARK, breakLine: false, margin: 0,
    paraSpaceAfterPt: 12, hanging: 0
  });
}

function card(slide, x, y, w, h, heading, body, accent=NAVY) {
  slide.addShape(pptx.ShapeType.roundRect, { x, y, w, h, rectRadius: 0.08, fill: { color: WHITE }, line: { color: "CDD6E2", width: 1 } });
  slide.addShape(pptx.ShapeType.rect, { x, y, w: 0.08, h, fill: { color: accent }, line: { color: accent } });
  slide.addText(heading, { x: x+0.25, y: y+0.16, w: w-0.45, h: 0.38, fontSize: 15, bold: true, color: accent, margin: 0 });
  slide.addText(body, { x: x+0.25, y: y+0.62, w: w-0.45, h: h-0.78, fontSize: 12, color: DARK, margin: 0, breakLine: false });
}

// 1 — Cover
let slide = pptx.addSlide();
slide.background = { color: NAVY };
slide.addShape(pptx.ShapeType.rect, { x: 0, y: 0, w: 13.333, h: 0.16, fill: { color: MAROON }, line: { color: MAROON } });
slide.addText("CAMPUS HELP DESK", { x: 0.8, y: 1.05, w: 11.7, h: 0.5, fontSize: 16, bold: true, charSpacing: 3, color: "DCE5F1", align: "center", margin: 0 });
slide.addText("Queue Manager", { x: 0.8, y: 1.72, w: 11.7, h: 1.15, fontSize: 38, bold: true, color: WHITE, align: "center", margin: 0 });
slide.addShape(pptx.ShapeType.line, { x: 4.1, y: 3.05, w: 5.1, h: 0, line: { color: MAROON, width: 4 } });
slide.addText("CSC2105 • Object Oriented Programming", { x: 1.2, y: 3.35, w: 11, h: 0.42, fontSize: 16, color: "DCE5F1", align: "center", margin: 0 });
slide.addText("Project Presentation", { x: 1.2, y: 4.05, w: 11, h: 0.42, fontSize: 20, bold: true, color: WHITE, align: "center", margin: 0 });
slide.addText("Student: ____________________\nRegistration No.: ____________________", { x: 3.4, y: 5.35, w: 6.5, h: 0.75, fontSize: 12, color: "DCE5F1", align: "center", margin: 0 });

// 2 — Agenda
slide = pptx.addSlide("UCU");
title(slide, "Presentation Roadmap");
const agenda = [
  ["01", "Problem & scope"],
  ["02", "UML design"],
  ["03", "Encapsulation & abstraction"],
  ["04", "Inheritance & reusability"],
  ["05", "Polymorphism"],
  ["06", "Integrity, testing & demo"]
];
agenda.forEach((a, i) => {
  const col = i % 3;
  const row = Math.floor(i / 3);
  card(slide, 0.65 + col*4.15, 1.55 + row*2.15, 3.75, 1.65, a[0], a[1], i === 5 ? MAROON : NAVY);
});

// 3 — Problem
slide = pptx.addSlide("UCU");
title(slide, "Problem, Objectives and Scope");
card(slide, 0.65, 1.55, 3.75, 4.7, "Problem", "Manual help-desk queues lose track of:\n• who is waiting\n• who is currently being served\n• which requests are completed", MAROON);
card(slide, 4.78, 1.55, 3.75, 4.7, "Objectives", "• Register technical and academic tickets\n• Preserve first-in, first-out order\n• Enforce one active ticket\n• Search and report accurate counts", NAVY);
card(slide, 8.91, 1.55, 3.75, 4.7, "Scope", "• Java console application\n• In-memory storage\n• Ticket numbers restart per run\n• No database or staff accounts", "52657A");

// 4 — UML
slide = pptx.addSlide("UCU");
title(slide, "Milestone 1 — UML and Object-Oriented Design");

slide.addShape(pptx.ShapeType.roundRect, { x: 0.75, y: 1.55, w: 3.15, h: 1.75, fill: { color: WHITE }, line: { color: NAVY, width: 1.5 } });
slide.addText("Ticket  <<abstract>>", { x: 0.95, y: 1.72, w: 2.75, h: 0.35, fontSize: 16, bold: true, color: NAVY, align: "center", margin: 0 });
slide.addText("- ticketNumber\n- studentName\n- description\n- status", { x: 1.05, y: 2.22, w: 2.55, h: 0.85, fontSize: 12, color: DARK, margin: 0 });

slide.addShape(pptx.ShapeType.chevron, { x: 4.05, y: 2.05, w: 0.75, h: 0.55, fill: { color: MAROON }, line: { color: MAROON } });
slide.addText("inherits", { x: 3.91, y: 2.67, w: 1.05, h: 0.25, fontSize: 9, color: MAROON, align: "center", margin: 0 });

slide.addShape(pptx.ShapeType.roundRect, { x: 5.05, y: 1.55, w: 3.15, h: 1.75, fill: { color: WHITE }, line: { color: NAVY, width: 1.5 } });
slide.addText("TechnicalTicket", { x: 5.25, y: 2.12, w: 2.75, h: 0.35, fontSize: 16, bold: true, color: NAVY, align: "center", margin: 0 });
slide.addText("Service: Technical support", { x: 5.30, y: 2.58, w: 2.65, h: 0.35, fontSize: 11, color: DARK, align: "center", margin: 0 });

slide.addShape(pptx.ShapeType.roundRect, { x: 8.55, y: 1.55, w: 3.15, h: 1.75, fill: { color: WHITE }, line: { color: NAVY, width: 1.5 } });
slide.addText("AcademicTicket", { x: 8.75, y: 2.12, w: 2.75, h: 0.35, fontSize: 16, bold: true, color: NAVY, align: "center", margin: 0 });
slide.addText("Service: Academic assistance", { x: 8.80, y: 2.58, w: 2.65, h: 0.35, fontSize: 11, color: DARK, align: "center", margin: 0 });

slide.addShape(pptx.ShapeType.roundRect, { x: 3.25, y: 4.35, w: 3.75, h: 1.85, fill: { color: WHITE }, line: { color: NAVY, width: 1.5 } });
slide.addText("HelpDeskQueue", { x: 3.45, y: 4.56, w: 3.35, h: 0.35, fontSize: 16, bold: true, color: NAVY, align: "center", margin: 0 });
slide.addText("1 queue manages 0..* tickets\nwaiting • active • completed", { x: 3.55, y: 5.05, w: 3.15, h: 0.65, fontSize: 12, color: DARK, align: "center", margin: 0 });
slide.addShape(pptx.ShapeType.diamond, { x: 7.35, y: 4.75, w: 0.55, h: 0.55, fill: { color: MAROON }, line: { color: MAROON } });
slide.addText("Aggregation", { x: 7.95, y: 4.88, w: 1.5, h: 0.28, fontSize: 11, bold: true, color: MAROON, margin: 0 });

// 5 — Encapsulation
slide = pptx.addSlide("UCU");
title(slide, "Milestone 2 — Encapsulation and Abstraction");
card(slide, 0.65, 1.55, 3.75, 4.85, "Encapsulation", "• Ticket fields are private\n• Identity fields are final\n• Status changes through lifecycle methods\n• Internal collections are protected\n• Callers receive immutable snapshots", MAROON);
card(slide, 4.78, 1.55, 3.75, 4.85, "Abstraction", "• Ticket is abstract\n• getServiceDescription() is the contract\n• Queue hides collection implementation\n• Main does not manage tickets directly", NAVY);
card(slide, 8.91, 1.55, 3.75, 4.85, "Validation", "• Reject null or blank names\n• Reject null or blank descriptions\n• Reject serving with no queue entry\n• Reject completion without active ticket\n• Reject illegal status transitions", GREEN);

// 6 — Lifecycle
slide = pptx.addSlide("UCU");
title(slide, "Controlled Ticket Lifecycle");
const states = [
  { x: 0.85, text: "WAITING", c: NAVY },
  { x: 4.88, text: "IN_PROGRESS", c: MAROON },
  { x: 8.91, text: "COMPLETED", c: GREEN }
];
states.forEach((s) => {
  slide.addShape(pptx.ShapeType.ellipse, { x: s.x, y: 2.05, w: 3.45, h: 1.35, fill: { color: s.c }, line: { color: s.c } });
  slide.addText(s.text, { x: s.x+0.25, y: 2.48, w: 2.95, h: 0.35, fontSize: 18, bold: true, color: WHITE, align: "center", margin: 0 });
});
slide.addText("→", { x: 4.25, y: 2.35, w: 0.55, h: 0.55, fontSize: 30, bold: true, color: MAROON, align: "center", margin: 0 });
slide.addText("→", { x: 8.28, y: 2.35, w: 0.55, h: 0.55, fontSize: 30, bold: true, color: MAROON, align: "center", margin: 0 });
slide.addText("start()", { x: 4.20, y: 3.55, w: 0.65, h: 0.3, fontSize: 11, color: DARK, align: "center", margin: 0 });
slide.addText("complete()", { x: 8.15, y: 3.55, w: 0.85, h: 0.3, fontSize: 11, color: DARK, align: "center", margin: 0 });
card(slide, 2.1, 4.3, 9.1, 1.45, "Integrity Rule", "A ticket can move forward only once. Illegal transitions throw IllegalStateException instead of silently changing state.", MAROON);

// 7 — Inheritance
slide = pptx.addSlide("UCU");
title(slide, "Milestone 3 — Inheritance and Reusability");
card(slide, 0.65, 1.55, 5.75, 4.85, "What Is Reused", "The TechnicalTicket and AcademicTicket subclasses inherit:\n• validated ticket identity\n• student name and description\n• ticket status\n• lifecycle rules\n• shared formatting and getters", NAVY);
card(slide, 6.78, 1.55, 5.85, 2.15, "Specialized Behaviour", "Each subclass supplies only:\nTechnical → “Technical support”\nAcademic → “Academic assistance”", MAROON);
card(slide, 6.78, 4.05, 5.85, 2.35, "Inheritance Risk and Mitigation", "Risk: subclasses may override shared behaviour and break assumptions.\nMitigation: shared fields are private and lifecycle/display methods are final.", GREEN);

// 8 — Polymorphism
slide = pptx.addSlide("UCU");
title(slide, "Milestone 4 — Polymorphism");
slide.addText("List<Ticket> tickets", { x: 0.75, y: 1.45, w: 3.2, h: 0.45, fontSize: 18, bold: true, color: NAVY, margin: 0 });
slide.addShape(pptx.ShapeType.roundRect, { x: 0.75, y: 2.05, w: 5.05, h: 3.75, fill: { color: "172033" }, line: { color: "172033" } });
slide.addText([
  "List<Ticket> tickets = List.of(",
  "  new TechnicalTicket(...),",
  "  new AcademicTicket(...));",
  "",
  "for (Ticket ticket : tickets) {",
  "  System.out.println(",
  "    ticket.getServiceDescription());",
  "}"
].join("\n"), { x: 1.05, y: 2.32, w: 4.45, h: 2.95, fontFace: "Consolas", fontSize: 13, color: "F8FAFC", margin: 0 });
card(slide, 6.15, 2.05, 6.45, 1.55, "TechnicalTicket", "Runtime call returns: Technical support", NAVY);
card(slide, 6.15, 3.85, 6.45, 1.55, "AcademicTicket", "Runtime call returns: Academic assistance", MAROON);

// 9 — Testing
slide = pptx.addSlide("UCU");
title(slide, "Milestone 5 — Testing and Data Integrity");
slide.addShape(pptx.ShapeType.roundRect, { x: 0.75, y: 1.55, w: 3.1, h: 4.75, fill: { color: NAVY }, line: { color: NAVY } });
slide.addText("15", { x: 1.05, y: 2.05, w: 2.5, h: 1.2, fontSize: 54, bold: true, color: WHITE, align: "center", margin: 0 });
slide.addText("PASSED", { x: 1.05, y: 3.25, w: 2.5, h: 0.5, fontSize: 20, bold: true, color: "DCE5F1", align: "center", margin: 0 });
slide.addText("0 FAILED", { x: 1.05, y: 4.25, w: 2.5, h: 0.45, fontSize: 18, bold: true, color: "7EE2A8", align: "center", margin: 0 });
slide.addText("Verified Java test runner", { x: 1.05, y: 5.25, w: 2.5, h: 0.45, fontSize: 11, color: "DCE5F1", align: "center", margin: 0 });

card(slide, 4.25, 1.55, 4.0, 2.15, "Tested", "Registration • unique numbers\nBlank input • FIFO queue\nSearch • counts • polymorphism", NAVY);
card(slide, 8.55, 1.55, 4.05, 2.15, "Integrity", "No repeated active ticket\nNo completion without active ticket\nNo illegal status transition", GREEN);
card(slide, 4.25, 4.05, 8.35, 2.25, "Test Command", "javac -d out *.java\njava -cp out HelpDeskQueueTest\n\nTest results: 15 passed, 0 failed", MAROON);

// 10 — Demo
slide = pptx.addSlide("UCU");
title(slide, "Live Demonstration — Five Minutes");
const demo = [
  "Start Main and show the menu",
  "Register HD-0001 as Technical",
  "Register HD-0002 as Academic",
  "View FIFO waiting queue",
  "Serve one ticket; prevent a second active ticket",
  "Complete it; search and show statistics",
  "Run HelpDeskQueueTest"
];
demo.forEach((t, i) => {
  const y = 1.48 + i*0.72;
  slide.addShape(pptx.ShapeType.ellipse, { x: 0.75, y, w: 0.42, h: 0.42, fill: { color: i===6 ? GREEN : NAVY }, line: { color: i===6 ? GREEN : NAVY } });
  slide.addText(String(i+1), { x: 0.75, y: y+0.07, w: 0.42, h: 0.22, fontSize: 10, bold: true, color: WHITE, align: "center", margin: 0 });
  slide.addText(t, { x: 1.35, y: y-0.01, w: 11.1, h: 0.42, fontSize: 15, color: DARK, margin: 0 });
});

// 11 — Conclusion
slide = pptx.addSlide("UCU");
title(slide, "Conclusion and Defence Summary");
bullets(slide, [
  "Problem: organized, fair, trackable help-desk ticket management",
  "Design: UML with inheritance, aggregation and lifecycle states",
  "OOP: encapsulation, abstraction, inheritance and polymorphism",
  "Integrity: validation and guarded transitions",
  "Verification: 15 automated tests passing",
  "Limitation: in-memory data; future database/file persistence"
], 0.85, 1.55, 11.8, 18);
slide.addText("Thank You", { x: 4.2, y: 6.12, w: 5, h: 0.55, fontSize: 26, bold: true, color: MAROON, align: "center", margin: 0 });

pptx.writeFile({ fileName: "Campus_Help_Desk_Presentation.pptx" });
