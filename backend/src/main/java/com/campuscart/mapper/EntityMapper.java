package com.campuscart.mapper;

import com.campuscart.dto.*;
import com.campuscart.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EntityMapper {

    public StudentDto toStudentDto(Student student) {
        StudentDto dto = new StudentDto();
        dto.setId(student.getId());
        dto.setFullName(student.getFullName());
        dto.setEmail(student.getEmail());
        dto.setStudentId(student.getStudentId());
        dto.setDepartment(student.getDepartment());
        dto.setSemester(student.getSemester());
        dto.setPhoneNumber(student.getPhoneNumber());
        dto.setRole(student.getRole());
        dto.setEnabled(student.isEnabled());
        dto.setBio(student.getBio());
        dto.setCreatedAt(student.getCreatedAt());
        return dto;
    }

    public CategoryDto toCategoryDto(Category category, long productCount) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setName(category.getName());
        dto.setSlug(category.getSlug());
        dto.setDescription(category.getDescription());
        dto.setIconName(category.getIconName());
        dto.setProductCount(productCount);
        return dto;
    }

    public ProductImageDto toProductImageDto(ProductImage image) {
        ProductImageDto dto = new ProductImageDto();
        dto.setId(image.getId());
        dto.setFileName(image.getFileName());
        dto.setImageUrl(image.getImageUrl());
        dto.setContentType(image.getContentType());
        dto.setFileSize(image.getFileSize());
        dto.setPrimary(image.isPrimary());
        dto.setSortOrder(image.getSortOrder());
        return dto;
    }

    public ProductDto toProductDto(Product product, boolean inWishlist) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setTitle(product.getTitle());
        dto.setDescription(product.getDescription());
        dto.setPrice(product.getPrice());
        dto.setOriginalPrice(product.getOriginalPrice());
        dto.setCondition(product.getCondition());
        dto.setStatus(product.getStatus());
        dto.setFeatured(product.isFeatured());

        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
            dto.setCategorySlug(product.getCategory().getSlug());
        }

        if (product.getSeller() != null) {
            dto.setSellerId(product.getSeller().getId());
            dto.setSellerName(product.getSeller().getFullName());
            dto.setSellerDepartment(product.getSeller().getDepartment());
            dto.setSellerSemester(product.getSeller().getSemester());
        }

        List<ProductImageDto> imageDtos = new ArrayList<>();
        String primaryUrl = null;
        if (product.getImages() != null) {
            for (ProductImage img : product.getImages()) {
                ProductImageDto imgDto = toProductImageDto(img);
                imageDtos.add(imgDto);
                if (img.isPrimary() || primaryUrl == null) {
                    primaryUrl = img.getImageUrl();
                }
            }
        }
        dto.setImages(imageDtos);
        dto.setPrimaryImageUrl(primaryUrl);
        dto.setInWishlist(inWishlist);
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        return dto;
    }

    public MessageDto toMessageDto(Message message) {
        MessageDto dto = new MessageDto();
        dto.setId(message.getId());
        dto.setConversationId(message.getConversation().getId());
        dto.setSenderId(message.getSender().getId());
        dto.setSenderName(message.getSender().getFullName());
        dto.setContent(message.getContent());
        dto.setRead(message.isRead());
        dto.setCreatedAt(message.getCreatedAt());
        return dto;
    }

    public MeetupDto toMeetupDto(Meetup meetup) {
        if (meetup == null) return null;
        MeetupDto dto = new MeetupDto();
        dto.setId(meetup.getId());
        dto.setPurchaseRequestId(meetup.getPurchaseRequest().getId());
        dto.setProductId(meetup.getPurchaseRequest().getProduct().getId());
        dto.setProductTitle(meetup.getPurchaseRequest().getProduct().getTitle());
        dto.setProposedById(meetup.getProposedBy().getId());
        dto.setProposedByName(meetup.getProposedBy().getFullName());
        dto.setLocation(meetup.getLocation());
        dto.setMeetupDate(meetup.getMeetupDate());
        dto.setMeetupTime(meetup.getMeetupTime());
        dto.setNotes(meetup.getNotes());
        dto.setBuyerConfirmed(meetup.isBuyerConfirmed());
        dto.setSellerConfirmed(meetup.isSellerConfirmed());
        dto.setStatus(meetup.getStatus());
        dto.setUpdatedAt(meetup.getUpdatedAt());
        return dto;
    }

    public TransactionDto toTransactionDto(Transaction transaction) {
        if (transaction == null) return null;
        TransactionDto dto = new TransactionDto();
        dto.setId(transaction.getId());
        dto.setPurchaseRequestId(transaction.getPurchaseRequest().getId());
        dto.setProductId(transaction.getProduct().getId());
        dto.setProductTitle(transaction.getProduct().getTitle());
        dto.setBuyerId(transaction.getBuyer().getId());
        dto.setBuyerName(transaction.getBuyer().getFullName());
        dto.setSellerId(transaction.getSeller().getId());
        dto.setSellerName(transaction.getSeller().getFullName());
        dto.setAgreedPrice(transaction.getAgreedPrice());
        dto.setPaymentMethodNote(transaction.getPaymentMethodNote());
        dto.setBuyerConfirmed(transaction.isBuyerConfirmed());
        dto.setSellerConfirmed(transaction.isSellerConfirmed());
        dto.setStatus(transaction.getStatus());
        dto.setCompletedAt(transaction.getCompletedAt());
        dto.setCreatedAt(transaction.getCreatedAt());
        return dto;
    }

    public PurchaseRequestDto toPurchaseRequestDto(PurchaseRequest pr) {
        return toPurchaseRequestDto(pr, null, null);
    }

    public PurchaseRequestDto toPurchaseRequestDto(PurchaseRequest pr, Integer queuePosition, Integer queueLength) {
        PurchaseRequestDto dto = new PurchaseRequestDto();
        dto.setId(pr.getId());
        dto.setProductId(pr.getProduct().getId());
        dto.setProductTitle(pr.getProduct().getTitle());
        dto.setProductPrice(pr.getProduct().getPrice());
        dto.setProductStatus(pr.getProduct().getStatus().name());
        String primaryImg = pr.getProduct().getImages().stream()
                .filter(ProductImage::isPrimary)
                .map(ProductImage::getImageUrl)
                .findFirst()
                .orElseGet(() -> pr.getProduct().getImages().stream()
                        .map(ProductImage::getImageUrl)
                        .findFirst()
                        .orElse(null));
        dto.setProductImageUrl(primaryImg);

        dto.setBuyerId(pr.getBuyer().getId());
        dto.setBuyerName(pr.getBuyer().getFullName());
        dto.setBuyerDepartment(pr.getBuyer().getDepartment());

        dto.setSellerId(pr.getSeller().getId());
        dto.setSellerName(pr.getSeller().getFullName());
        dto.setSellerDepartment(pr.getSeller().getDepartment());

        // Share contact phone numbers only once the request is accepted or completed
        if (pr.getStatus() == PurchaseRequestStatus.ACCEPTED || pr.getStatus() == PurchaseRequestStatus.COMPLETED) {
            dto.setBuyerPhone(pr.getBuyer().getPhoneNumber());
            dto.setSellerPhone(pr.getSeller().getPhoneNumber());
        }

        dto.setStatus(pr.getStatus());
        dto.setReservationStatus(deriveReservationStatus(pr));
        dto.setQueuePosition(queuePosition);
        dto.setQueueLength(queueLength);
        dto.setPromotedFromQueue(pr.isPromotedFromQueue());
        dto.setAcceptedAt(pr.getAcceptedAt());
        dto.setExpiresAt(pr.getExpiresAt());
        dto.setBuyerNote(pr.getBuyerNote());
        dto.setSellerResponseNote(pr.getSellerResponseNote());
        dto.setMeetup(toMeetupDto(pr.getMeetup()));
        dto.setTransaction(toTransactionDto(pr.getTransaction()));
        dto.setCreatedAt(pr.getCreatedAt());
        dto.setUpdatedAt(pr.getUpdatedAt());
        return dto;
    }

    private String deriveReservationStatus(PurchaseRequest pr) {
        return switch (pr.getStatus()) {
            case ACCEPTED -> "ACTIVE";
            case REQUESTED -> "WAITING";
            case EXPIRED -> "EXPIRED";
            case CANCELLED -> "CANCELLED";
            case COMPLETED -> "COMPLETED";
            case CLOSED -> "CLOSED";
            case REJECTED -> "REJECTED";
        };
    }

    public ReportDto toReportDto(Report report) {
        ReportDto dto = new ReportDto();
        dto.setId(report.getId());
        dto.setProductId(report.getProduct().getId());
        dto.setProductTitle(report.getProduct().getTitle());
        dto.setProductStatus(report.getProduct().getStatus().name());
        dto.setSellerId(report.getProduct().getSeller().getId());
        dto.setSellerName(report.getProduct().getSeller().getFullName());
        dto.setReporterId(report.getReporter().getId());
        dto.setReporterName(report.getReporter().getFullName());
        dto.setReason(report.getReason());
        dto.setDetails(report.getDetails());
        dto.setStatus(report.getStatus());
        dto.setAdminNotes(report.getAdminNotes());
        dto.setCreatedAt(report.getCreatedAt());
        return dto;
    }
}
