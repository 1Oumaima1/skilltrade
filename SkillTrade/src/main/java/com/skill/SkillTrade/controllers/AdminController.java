package com.skill.SkillTrade.controllers;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.skill.SkillTrade.dto.DashboardStatsDTO;
import com.skill.SkillTrade.entities.Utilisateur;
import com.skill.SkillTrade.repositories.UtilisateurRepository;
import com.skill.SkillTrade.services.StatisticsService;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UtilisateurRepository utilisateurRepository;
    private final StatisticsService statisticsService;

    public AdminController(UtilisateurRepository utilisateurRepository, StatisticsService statisticsService) {
        this.utilisateurRepository = utilisateurRepository;
        this.statisticsService = statisticsService;
    }
	
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Initialiser les valeurs par défaut pour éviter les erreurs de template si le try échoue
        model.addAttribute("stats", new DashboardStatsDTO());
        model.addAttribute("recentUsers", new ArrayList<Utilisateur>());
        model.addAttribute("recentReports", new ArrayList<>());
        model.addAttribute("servicesToday", 0);
        model.addAttribute("newUsersToday", 0);
        model.addAttribute("ordersToday", 0);
        model.addAttribute("revenueToday", 0.0);
        model.addAttribute("lastUpdate", LocalDateTime.now().toString());

        try {
            // Get dashboard statistics
            DashboardStatsDTO stats = statisticsService.getDashboardStats();
            model.addAttribute("stats", stats);

            // Add additional data required by template
            List<Utilisateur> recentUsers = utilisateurRepository.findAll().stream()
                .filter(u -> u.getCreatedAt() != null) // Protection contre NullPointerException
                .sorted((u1, u2) -> u2.getCreatedAt().compareTo(u1.getCreatedAt()))
                .limit(5)
                .collect(Collectors.toList());
            model.addAttribute("recentUsers", recentUsers);

            // Mock data for reports (you can implement proper service later)
            List<Object> recentReports = new ArrayList<>();
            model.addAttribute("recentReports", recentReports);

            // Mock activity data
            model.addAttribute("servicesToday", 2);
            model.addAttribute("newUsersToday", 1);
            model.addAttribute("ordersToday", 5);
            model.addAttribute("revenueToday", 2400.0);
            model.addAttribute("lastUpdate", LocalDateTime.now().toString());

            return "admin/dashboard_admin";
        } catch (Exception e) {
            // Fallback if statistics service fails
            model.addAttribute("error", "Erreur lors du chargement des statistiques: " + e.getMessage());
            // Les attributs par défaut ont déjà été définis au début de la méthode
            return "admin/dashboard_admin";
        }
    }

    @GetMapping("/services")
    public String services(Model model) {
        // TODO: Implement services management page
        return "admin/admin_services";
    }

    @GetMapping("/categories")
    public String categories(Model model) {
        // TODO: Implement categories management page
        return "admin/admin_categories";
    }

    @GetMapping("/transactions")
    public String transactions(Model model) {
        // TODO: Implement transactions page
        return "admin/admin_transactions";
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        // TODO: Implement reports page
        return "admin/admin_reports";
    }

    @GetMapping("/settings")
    public String settings(Model model) {
        // TODO: Implement settings page
        return "admin/admin_settings";
    }

    @GetMapping("/users")
    public String users(Model model) {
        List<Utilisateur> users = utilisateurRepository.findAll();
        model.addAttribute("users", users);
        return "admin/admin_users";
    }

    @GetMapping("/export-users/excel")
    public ResponseEntity<byte[]> exportUsersExcel() throws IOException {
        List<Utilisateur> users = utilisateurRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Utilisateurs");

            // Create header row
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("ID");
            headerRow.createCell(1).setCellValue("Nom Complet");
            headerRow.createCell(2).setCellValue("Email");
            headerRow.createCell(3).setCellValue("Téléphone");
            headerRow.createCell(4).setCellValue("Rôle");
            headerRow.createCell(5).setCellValue("Date d'inscription");

            // Fill data rows
            int rowNum = 1;
            for (Utilisateur user : users) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(user.getId());
                row.createCell(1).setCellValue(user.getNomComplet());
                row.createCell(2).setCellValue(user.getEmail());
                row.createCell(3).setCellValue(user.getTelephone() != null ? user.getTelephone() : "");
                row.createCell(4).setCellValue(user.getRole().toString());
                row.createCell(5).setCellValue(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "");
            }

            // Auto-size columns
            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "utilisateurs.xlsx");

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(outputStream.toByteArray());
        }
    }

    @GetMapping("/export-users/pdf")
    public ResponseEntity<byte[]> exportUsersPdf() throws IOException, DocumentException {
        List<Utilisateur> users = utilisateurRepository.findAll();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, outputStream);
        document.open();

        // Add title
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Paragraph title = new Paragraph("Liste des Utilisateurs", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(20);
        document.add(title);

        // Create table
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);

        // Add headers
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        PdfPCell headerCell;

        headerCell = new PdfPCell(new Phrase("ID", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Nom Complet", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Email", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Téléphone", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Rôle", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        headerCell = new PdfPCell(new Phrase("Date d'inscription", headerFont));
        headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(headerCell);

        // Add data rows
        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10);
        for (Utilisateur user : users) {
            table.addCell(new Phrase(String.valueOf(user.getId()), dataFont));
            table.addCell(new Phrase(user.getNomComplet(), dataFont));
            table.addCell(new Phrase(user.getEmail(), dataFont));
			table.addCell(new Phrase(user.getTelephone() != null ? user.getTelephone() : "", dataFont));
            table.addCell(new Phrase(user.getRole().toString(), dataFont));
            table.addCell(new Phrase(user.getCreatedAt() != null ? user.getCreatedAt().toString() : "", dataFont));
        }

        document.add(table);
        document.close();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "utilisateurs.pdf");

        return ResponseEntity.ok()
                .headers(headers)
                .body(outputStream.toByteArray());
    }

    @PostMapping("/users/create")
    public String createUser(@ModelAttribute Utilisateur user, RedirectAttributes redirectAttributes) {
        try {
            // Set default values
            if (user.getCreatedAt() == null) {
                user.setCreatedAt(LocalDateTime.now());
            }
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("CLIENT"); // Default role
            }
			
            utilisateurRepository.save(user);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur créé avec succès!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la création de l'utilisateur: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
