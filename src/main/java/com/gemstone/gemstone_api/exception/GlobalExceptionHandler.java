package com.gemstone.gemstone_api.exception;

import org.apache.tomcat.util.http.fileupload.impl.FileCountLimitExceededException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({MultipartException.class, MaxUploadSizeExceededException.class})
    public ModelAndView handleMultipartException(Exception ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        // Log the actual error for debugging (but don't show it to users)
        logger.error("File upload error: {}", ex.getMessage(), ex);

        // Check if it's a file count limit exception
        Throwable cause = ex.getCause();
        String errorMsg = "An error occurred while processing your request. Please contact the administrator.";
        
        if (cause != null) {
            Throwable rootCause = cause;
            while (rootCause.getCause() != null) {
                rootCause = rootCause.getCause();
            }
            
            if (rootCause instanceof FileCountLimitExceededException) {
                logger.error("File count limit exceeded. Too many files in upload request. Please reduce the number of images.");
                errorMsg = "Too many files selected. Please reduce the number of images and try again. Maximum 10 images allowed.";
            }
        }

        // Get the referer to redirect back to the form
        String referer = request.getHeader("Referer");
        String redirectUrl = (referer != null && !referer.isEmpty()) ? referer : "/admin/categories";

        // For form submissions, add flash attribute and redirect
        redirectAttributes.addFlashAttribute("errorMessage", errorMsg);
        return new ModelAndView("redirect:" + redirectUrl);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public void handleNoResourceFoundException(NoResourceFoundException ex, HttpServletRequest request) {
        // Ignore harmless browser/development tool requests
        String requestPath = request.getRequestURI();
        
        // Ignore common browser/development tool requests
        if (requestPath != null && (
            requestPath.startsWith("/.well-known/") ||
            requestPath.startsWith("/favicon.ico") ||
            requestPath.contains("devtools") ||
            requestPath.contains("chrome-extension")
        )) {
            // These are harmless browser requests, don't log as errors
            logger.debug("Ignoring browser request for non-existent resource: {}", requestPath);
            return;
        }
        
        // Log other resource not found errors at debug level (not error)
        logger.debug("Resource not found: {}", requestPath);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleAllExceptions(Exception ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        // Skip handling if it's a NoResourceFoundException (handled separately)
        if (ex instanceof NoResourceFoundException) {
            handleNoResourceFoundException((NoResourceFoundException) ex, request);
            return null;
        }

        // Log the actual error for debugging (but don't show it to users)
        logger.error("An error occurred: {}", ex.getMessage(), ex);

        // Determine if this is an AJAX request or a regular form submission
        String requestedWith = request.getHeader("X-Requested-With");
        boolean isAjax = "XMLHttpRequest".equals(requestedWith);

        // Get the referer to redirect back to the form
        String referer = request.getHeader("Referer");
        String redirectUrl = (referer != null && !referer.isEmpty()) ? referer : "/admin/categories";

        // For AJAX requests, return JSON error
        if (isAjax) {
            ModelAndView mav = new ModelAndView("jsonView");
            mav.addObject("error", "An error occurred. Please contact the administrator.");
            mav.addObject("success", false);
            return mav;
        }

        // For form submissions, add flash attribute and redirect
        redirectAttributes.addFlashAttribute("errorMessage", "An error occurred while processing your request. Please contact the administrator.");
        return new ModelAndView("redirect:" + redirectUrl);
    }
}

