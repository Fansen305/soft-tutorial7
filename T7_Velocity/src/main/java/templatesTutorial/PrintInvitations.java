package templatesTutorial;

import java.beans.XMLDecoder;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.VelocityEngine;

public class PrintInvitations {

    // Classpath-relative template locations (under src/main/resources/)
    private static final String TXT_TEMPLATE_PATH  = "templates/invitation.vm";
    private static final String HTML_TEMPLATE_PATH = "templates/invitation.html.vm";

    // Output files written to the project root at runtime
    private static final Path TXT_OUTPUT  = Paths.get("invitations.txt");
    private static final Path HTML_OUTPUT = Paths.get("invitations.html");

    @SuppressWarnings("unchecked")
    public static void main(String[] args) throws Exception {
        // 1) Read friends.xml -> List<Person> using XMLDecoder.
        //    Make sure friends.xml exists in the project root at runtime.
        List<Person> people;
        try (XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream("friends.xml")))) {
            people = (List<Person>) decoder.readObject();
        }

        // 2) Initialize Velocity with a classpath resource loader so that
        //    files in src/main/resources are visible on the runtime classpath.
        Properties props = new Properties();
        props.setProperty("resource.loaders", "class");
        props.setProperty("resource.loader.class.class",
                "org.apache.velocity.runtime.resource.loader.ClasspathResourceLoader");
        VelocityEngine ve = new VelocityEngine(props);
        ve.init();

        // (Optional) quick probe to verify the templates are on the classpath.
        // If either prints "false", check your template paths/locations.
        System.out.println("TEMPLATE TXT FOUND?  " +
                (PrintInvitations.class.getClassLoader().getResource(TXT_TEMPLATE_PATH)  != null));
        System.out.println("TEMPLATE HTML FOUND? " +
                (PrintInvitations.class.getClassLoader().getResource(HTML_TEMPLATE_PATH) != null));

        // 3) Render the plain-text invitations into a single file.
        renderAll(ve, TXT_TEMPLATE_PATH, people, TXT_OUTPUT, /*appendSeparator*/ true);

        // 4) Render the HTML invitations into a single HTML file.
        //    Typically the HTML template itself includes an <hr/> separator,
        //    so we do not force extra separators here (set to false).
        renderAll(ve, HTML_TEMPLATE_PATH, people, HTML_OUTPUT, /*appendSeparator*/ false);

        System.out.println("Done. Generated " + TXT_OUTPUT.toAbsolutePath());
        System.out.println("Done. Generated " + HTML_OUTPUT.toAbsolutePath());
    }

    /**
     * Renders all invitations for the provided people list using the given template
     * and writes the combined result to the output file.
     *
     * @param ve               Initialized VelocityEngine.
     * @param templatePath     Classpath path to the .vm template.
     * @param people           List of Person objects to render.
     * @param output           Target file path to write.
     * @param appendSeparator  If true, add a plain line separator between letters.
     *                         (Use true for the .txt version; false for HTML if your
     *                         .vm already contains <hr/> or equivalent.)
     */
    private static void renderAll(VelocityEngine ve,
                                  String templatePath,
                                  List<Person> people,
                                  Path output,
                                  boolean appendSeparator) throws IOException {
        Template tmpl = ve.getTemplate(templatePath, "UTF-8");

        StringBuilder sb = new StringBuilder();
        boolean first = true;

        for (Person p : people) {
            VelocityContext ctx = new VelocityContext();
            ctx.put("person", p);

            StringWriter w = new StringWriter();
            tmpl.merge(ctx, w);

            // Optionally insert a separator between rendered letters
            if (!first && appendSeparator) {
                sb.append(System.lineSeparator());
            }
            sb.append(w.toString());
            // Ensure each letter ends with a newline for plain text readability
            sb.append(System.lineSeparator());

            first = false;
        }

        // Write UTF-8 output
        Files.write(output, sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
