import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Writes a PDF receipt for a finished sale. */
public class ReceiptExporter {

    public void export(List<CartItem> cart, File file) throws IOException, DocumentException {
        try (FileOutputStream out = new FileOutputStream(file)) {
            Document doc = new Document();
            PdfWriter.getInstance(doc, out);
            doc.open();

            doc.add(new Paragraph("SALES RECEIPT",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));
            doc.add(new Paragraph("Date: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            for (String heading : new String[] {"Product", "Price", "Qty", "Subtotal"}) {
                table.addCell(heading);
            }
            double total = 0;
            for (CartItem item : cart) {
                table.addCell(item.getName());
                table.addCell(String.format("%.2f", item.getPrice()));
                table.addCell(String.valueOf(item.getQuantity()));
                table.addCell(String.format("%.2f", item.getSubtotal()));
                total += item.getSubtotal();
            }
            doc.add(table);
            doc.add(new Paragraph("TOTAL: " + String.format("%.2f", total)));
            doc.close();
        }
    }
}
