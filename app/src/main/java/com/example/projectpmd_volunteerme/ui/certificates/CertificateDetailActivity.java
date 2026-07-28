package com.example.projectpmd_volunteerme.ui.certificates;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.projectpmd_volunteerme.R;
import com.example.projectpmd_volunteerme.data.db.AppDatabase;
import com.example.projectpmd_volunteerme.data.model.Certificate;
import com.google.android.material.chip.Chip;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.io.image.ImageDataFactory;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Activity to display detailed certificate information
 */
public class CertificateDetailActivity extends AppCompatActivity {
    private static final String TAG = "CertificateDetailAct";

    private int certificateId;
    private TextView tvTitle;
    private TextView tvOrganizationName;
    private TextView tvDate;
    private TextView tvHours;
    private TextView tvDescription;
    private TextView tvSkills;
    private TextView tvSupervisorName;
    private TextView tvSupervisorContact;
    private Chip chipStatus;
    private Button btnGeneratePdf;
    private ImageView ivBack;
    private ExecutorService executorService;
    private SimpleDateFormat dateFormat;
    private Certificate currentCertificate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_certificate_detail);
            
            // Get certificate ID from intent
            certificateId = getIntent().getIntExtra("CERTIFICATE_ID", -1);
            if (certificateId == -1) {
                Toast.makeText(this, "Certificate not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            executorService = Executors.newSingleThreadExecutor();
            dateFormat = new SimpleDateFormat("MMMM dd, yyyy", Locale.US);
            
            // Initialize views
            initViews();
            setupClickListeners();
            
            // Load certificate data
            loadCertificateData();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Error initializing certificate details", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void initViews() {
        try {
            tvTitle = findViewById(R.id.tv_certificate_title);
            tvOrganizationName = findViewById(R.id.tv_organization_name);
            tvDate = findViewById(R.id.tv_certificate_date);
            tvHours = findViewById(R.id.tv_hours);
            tvDescription = findViewById(R.id.tv_description);
            tvSkills = findViewById(R.id.tv_skills);
            tvSupervisorName = findViewById(R.id.tv_supervisor_name);
            tvSupervisorContact = findViewById(R.id.tv_supervisor_contact);
            chipStatus = findViewById(R.id.chip_status);
            btnGeneratePdf = findViewById(R.id.btn_generate_pdf);
            ivBack = findViewById(R.id.iv_back);
        } catch (Exception e) {
            Log.e(TAG, "Error initializing views", e);
            throw e; // Rethrow to be caught by onCreate
        }
    }
    
    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());
        
        btnGeneratePdf.setOnClickListener(v -> {
            if (currentCertificate != null) {
                generateAndSavePdf();
            } else {
                Toast.makeText(this, "Certificate data not loaded", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void loadCertificateData() {
        executorService.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                Certificate certificate = db.certificateDao().getCertificateByIdSync(certificateId);
                
                runOnUiThread(() -> {
                    try {
                        if (certificate != null) {
                            currentCertificate = certificate;
                            displayCertificate(certificate);
                        } else {
                            Toast.makeText(this, "Certificate not found", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error updating UI", e);
                        Toast.makeText(this, "Error displaying certificate", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading certificate data", e);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Error loading certificate data", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }
    
    private void displayCertificate(Certificate certificate) {
        try {
            // Set certificate data
            tvTitle.setText(certificate.getCertificateTitle() != null ? 
                certificate.getCertificateTitle() : "Untitled Certificate");
                
            // Set organization name
            String orgName = certificate.getOrganizationName();
            tvOrganizationName.setText(orgName != null ? orgName : "");
            
            // Format and display date
            if (certificate.getIssueDate() != null) {
                tvDate.setText(dateFormat.format(certificate.getIssueDate()));
            } else {
                tvDate.setText("Unknown date");
            }
            
            // Set hours
            tvHours.setText(String.format(Locale.getDefault(), "%d hours", certificate.getHoursCompleted()));
            
            // Set description and skills
            tvDescription.setText(certificate.getDescription() != null ? 
                certificate.getDescription() : "No description available");
                
            tvSkills.setText(certificate.getSkills() != null ? 
                certificate.getSkills() : "No skills specified");
            
            // Set supervisor info
            tvSupervisorName.setText(certificate.getSupervisorName() != null ? 
                certificate.getSupervisorName() : "Not specified");
                
            tvSupervisorContact.setText(certificate.getSupervisorContact() != null ? 
                certificate.getSupervisorContact() : "Not specified");
            
            // Set verification status
            if (certificate.isVerified()) {
                chipStatus.setText(R.string.certificate_approved);
                chipStatus.setChipBackgroundColorResource(R.color.sage_green_light);
            } else {
                chipStatus.setText(R.string.certificate_pending);
                chipStatus.setChipBackgroundColorResource(R.color.pastel_yellow);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error displaying certificate", e);
            Toast.makeText(this, "Error displaying certificate details", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateAndSavePdf() {
        executorService.execute(() -> {
            try {
                // Create PDF file
                File pdfFile = createPdfFile();
                if (pdfFile == null) {
                    runOnUiThread(() -> Toast.makeText(this, "Error creating PDF file", Toast.LENGTH_SHORT).show());
                    return;
                }

                // Initialize PDF writer
                PdfWriter writer = new PdfWriter(pdfFile);
                PdfDocument pdf = new PdfDocument(writer);
                Document document = new Document(pdf);

                // Add content to PDF
                addPdfContent(document);

                // Close document
                document.close();

                // Update certificate path in database
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                db.certificateDao().updateCertificatePath(certificateId, pdfFile.getAbsolutePath());

                // Open PDF
                runOnUiThread(() -> openPdf(pdfFile));

            } catch (Exception e) {
                Log.e(TAG, "Error generating PDF", e);
                runOnUiThread(() -> Toast.makeText(this, "Error generating PDF", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private File createPdfFile() throws IOException {
        // Create directory if it doesn't exist
        File directory = new File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Certificates");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // Create file with timestamp
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String fileName = "Certificate_" + currentCertificate.getId() + "_" + timestamp + ".pdf";
        return new File(directory, fileName);
    }

    private void addPdfContent(Document document) throws IOException {
        // Add title
        Paragraph title = new Paragraph(currentCertificate.getCertificateTitle())
                .setTextAlignment(TextAlignment.CENTER)
                .setFontSize(24)
                .setBold();
        document.add(title);

        // Add organization name
        if (currentCertificate.getOrganizationName() != null) {
            Paragraph orgName = new Paragraph(currentCertificate.getOrganizationName())
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFontSize(18)
                    .setItalic();
            document.add(orgName);
        }

        // Add date and hours
        Table infoTable = new Table(2).useAllAvailableWidth();
        infoTable.addCell(new Cell().add(new Paragraph("Date Issued:")));
        infoTable.addCell(new Cell().add(new Paragraph(dateFormat.format(currentCertificate.getIssueDate()))));
        infoTable.addCell(new Cell().add(new Paragraph("Hours Completed:")));
        infoTable.addCell(new Cell().add(new Paragraph(String.valueOf(currentCertificate.getHoursCompleted()))));
        document.add(infoTable);

        // Add description
        document.add(new Paragraph("\nDescription:").setBold());
        document.add(new Paragraph(currentCertificate.getDescription()));

        // Add skills
        document.add(new Paragraph("\nSkills:").setBold());
        document.add(new Paragraph(currentCertificate.getSkills()));

        // Add supervisor information
        document.add(new Paragraph("\nSupervisor Information:").setBold());
        Table supervisorTable = new Table(2).useAllAvailableWidth();
        supervisorTable.addCell(new Cell().add(new Paragraph("Name:")));
        supervisorTable.addCell(new Cell().add(new Paragraph(currentCertificate.getSupervisorName())));
        supervisorTable.addCell(new Cell().add(new Paragraph("Contact:")));
        supervisorTable.addCell(new Cell().add(new Paragraph(currentCertificate.getSupervisorContact())));
        document.add(supervisorTable);

        // Add verification status
        document.add(new Paragraph("\nStatus:").setBold());
        document.add(new Paragraph(currentCertificate.isVerified() ? "Verified" : "Pending Verification"));

        // Add signatures if available
        if (currentCertificate.getOrganizationSignaturePath() != null || 
            currentCertificate.getVolunteerSignaturePath() != null) {
            document.add(new Paragraph("\nSignatures:").setBold());
            
            Table signatureTable = new Table(2).useAllAvailableWidth();
            
            if (currentCertificate.getOrganizationSignaturePath() != null) {
                try {
                    Bitmap orgSignature = BitmapFactory.decodeFile(currentCertificate.getOrganizationSignaturePath());
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    orgSignature.compress(Bitmap.CompressFormat.PNG, 100, stream);
                    byte[] orgSignatureBytes = stream.toByteArray();
                    
                    Image orgSignatureImage = new Image(ImageDataFactory.create(orgSignatureBytes));
                    orgSignatureImage.setWidth(UnitValue.createPercentValue(40));
                    signatureTable.addCell(new Cell().add(new Paragraph("Organization Signature:")));
                    signatureTable.addCell(new Cell().add(orgSignatureImage));
                } catch (Exception e) {
                    Log.e(TAG, "Error adding organization signature", e);
                }
            }
            
            if (currentCertificate.getVolunteerSignaturePath() != null) {
                try {
                    Bitmap volunteerSignature = BitmapFactory.decodeFile(currentCertificate.getVolunteerSignaturePath());
                    ByteArrayOutputStream stream = new ByteArrayOutputStream();
                    volunteerSignature.compress(Bitmap.CompressFormat.PNG, 100, stream);
                    byte[] volunteerSignatureBytes = stream.toByteArray();
                    
                    Image volunteerSignatureImage = new Image(ImageDataFactory.create(volunteerSignatureBytes));
                    volunteerSignatureImage.setWidth(UnitValue.createPercentValue(40));
                    signatureTable.addCell(new Cell().add(new Paragraph("Volunteer Signature:")));
                    signatureTable.addCell(new Cell().add(volunteerSignatureImage));
                } catch (Exception e) {
                    Log.e(TAG, "Error adding volunteer signature", e);
                }
            }
            
            document.add(signatureTable);
        }
    }

    private void openPdf(File pdfFile) {
        try {
            Uri pdfUri = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".provider",
                    pdfFile);

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening PDF", e);
            Toast.makeText(this, "Error opening PDF", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
    }
} 