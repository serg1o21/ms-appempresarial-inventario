package com.appempresarial.ms_appempresarial_inventario.util;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleEntrada;
import com.appempresarial.ms_appempresarial_inventario.persistance.entities.DetalleSalida;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

public class PDFUtil {

    public static byte[] generarPDFDetalleEntrada(String titulo, List<DetalleEntrada> detalles, String logoPath) {
        return generarPDFGenerico(titulo, detalles, logoPath);
    }

    public static byte[] generarPDFDetalleSalida(String titulo, List<DetalleSalida> detalles, String logoPath) {
        return generarPDFGenerico(titulo, detalles, logoPath);
    }

    // Método genérico para Entrada o Salida
    private static byte[] generarPDFGenerico(String tituloDocumento, List<?> detalles, String logoPath) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 72, 36);
            PdfWriter.getInstance(document, baos);
            document.open();

            // ====== ENCABEZADO ======
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new int[]{1, 4});
            headerTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            headerTable.getDefaultCell().setVerticalAlignment(Element.ALIGN_MIDDLE);

            // Logo
            PdfPCell logoCell;
            try (InputStream is = new FileInputStream(logoPath)) {
                Image logo = Image.getInstance(is.readAllBytes());
                logo.scaleToFit(60, 60);
                logoCell = new PdfPCell(logo, false);
            } catch (Exception e) {
                logoCell = new PdfPCell(new Phrase(""));
            }
            logoCell.setBorder(Rectangle.NO_BORDER);
            logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            headerTable.addCell(logoCell);

            // Texto encabezado
            PdfPCell textCell = new PdfPCell();
            textCell.setBorder(Rectangle.NO_BORDER);
            textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            textCell.setPaddingLeft(-40f);

            Paragraph nombreEmpresa = new Paragraph("APPEMPRESARIAL",
                    new Font(Font.HELVETICA, 18, Font.BOLD, new Color(42, 8, 69)));
            nombreEmpresa.setAlignment(Element.ALIGN_LEFT);

            Paragraph titulo = new Paragraph(tituloDocumento,
                    new Font(Font.HELVETICA, 14, Font.BOLD, new Color(42, 8, 69)));
            titulo.setAlignment(Element.ALIGN_LEFT);

            Paragraph fecha = new Paragraph("Fecha: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY));
            fecha.setAlignment(Element.ALIGN_LEFT);

            textCell.addElement(nombreEmpresa);
            textCell.addElement(titulo);
            textCell.addElement(fecha);
            headerTable.addCell(textCell);

            document.add(headerTable);
            document.add(new Paragraph(" "));

            // ====== TABLA DETALLES ======
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new int[]{4, 2, 2, 2});
            table.setSpacingBefore(10f);

            Font fontHeader = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
            Color headerColor = new Color(42, 8, 69);
            Stream.of("Producto", "Cantidad", "Precio Unitario", "Subtotal (S/.)")
                    .forEach(title -> {
                        PdfPCell cell = new PdfPCell(new Phrase(title, fontHeader));
                        cell.setBackgroundColor(headerColor);
                        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        cell.setPadding(5f);
                        table.addCell(cell);
                    });

            double totalGeneral = 0;
            Font fontBody = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.BLACK);
            Color rowColor1 = new Color(245, 245, 245);
            Color rowColor2 = Color.WHITE;
            int rowNum = 0;

            for (Object obj : detalles) {
                String nombreProducto;
                double cantidad;
                double precioUnitario;

                if (obj instanceof DetalleEntrada d) {
                    nombreProducto = d.getProducto().getNombre();
                    cantidad = d.getCantidad();
                    precioUnitario = d.getPrecioUnitario();
                } else if (obj instanceof DetalleSalida d) {
                    nombreProducto = d.getProducto().getNombre();
                    cantidad = d.getCantidad();
                    precioUnitario = d.getPrecioUnitario();
                } else {
                    continue;
                }

                Color background = (rowNum % 2 == 0) ? rowColor1 : rowColor2;

                PdfPCell c1 = new PdfPCell(new Phrase(nombreProducto, fontBody));
                c1.setBackgroundColor(background);
                c1.setPadding(5f);

                PdfPCell c2 = new PdfPCell(new Phrase(String.valueOf(cantidad), fontBody));
                c2.setBackgroundColor(background);
                c2.setHorizontalAlignment(Element.ALIGN_CENTER);
                c2.setPadding(5f);

                PdfPCell c3 = new PdfPCell(new Phrase(String.format("%.2f", precioUnitario), fontBody));
                c3.setBackgroundColor(background);
                c3.setHorizontalAlignment(Element.ALIGN_RIGHT);
                c3.setPadding(5f);

                double subtotal = cantidad * precioUnitario;
                totalGeneral += subtotal;

                PdfPCell c4 = new PdfPCell(new Phrase(String.format("%.2f", subtotal), fontBody));
                c4.setBackgroundColor(background);
                c4.setHorizontalAlignment(Element.ALIGN_RIGHT);
                c4.setPadding(5f);

                table.addCell(c1);
                table.addCell(c2);
                table.addCell(c3);
                table.addCell(c4);

                rowNum++;
            }

            document.add(table);

            // ====== TOTAL ======
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(100);
            totalTable.setWidths(new int[]{8, 2});
            totalTable.setSpacingBefore(10f);

            PdfPCell totalLabel = new PdfPCell(new Phrase("Total en soles:",
                    new Font(Font.HELVETICA, 12, Font.BOLD, Color.BLACK)));
            totalLabel.setBorder(Rectangle.TOP);
            totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalLabel.setPadding(5f);

            PdfPCell totalValue = new PdfPCell(new Phrase(String.format("%.2f", totalGeneral),
                    new Font(Font.HELVETICA, 12, Font.BOLD, Color.BLACK)));
            totalValue.setBorder(Rectangle.TOP);
            totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalValue.setPadding(5f);

            totalTable.addCell(totalLabel);
            totalTable.addCell(totalValue);
            document.add(totalTable);

            // ====== PIE DE PÁGINA ======
            Paragraph footer = new Paragraph("Software de Inventario - Todos los derechos reservados",
                    new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(20f);
            document.add(footer);

            document.close();
            return baos.toByteArray();

        } catch (DocumentException e) {
            throw new RuntimeException("Error al generar PDF", e);
        } catch (Exception e) {
            throw new RuntimeException("Error inesperado al generar PDF", e);
        }
    }
}
