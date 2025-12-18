// AttendMind Application JavaScript

// Utility functions
const AttendMind = {
    // API base URL
    API_BASE: '/api',

    // Show loading spinner
    showLoading: function (elementId) {
        const element = document.getElementById(elementId);
        if (element) {
            element.innerHTML = `
                <div class="text-center">
                    <div class="spinner-border text-primary" role="status">
                        <span class="visually-hidden">Loading...</span>
                    </div>
                    <p class="mt-2">Loading...</p>
                </div>
            `;
        }
    },

    // Show success message
    showSuccess: function (message, duration = 5000) {
        this.showAlert('success', message, duration);
    },

    // Show error message
    showError: function (message, duration = 0) {
        this.showAlert('danger', message, duration);
    },

    // Show info message
    showInfo: function (message, duration = 5000) {
        this.showAlert('info', message, duration);
    },

    // Generic alert function
    showAlert: function (type, message, duration = 5000) {
        // Remove existing alerts
        const existingAlerts = document.querySelectorAll('.alert-floating');
        existingAlerts.forEach(alert => alert.remove());

        // Create new alert
        const alertDiv = document.createElement('div');
        alertDiv.className = `alert alert-${type} alert-floating position-fixed`;
        alertDiv.style.cssText = `
            top: 20px;
            right: 20px;
            z-index: 9999;
            min-width: 300px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
        `;

        alertDiv.innerHTML = `
            <div class="d-flex align-items-center">
                <i class="fas fa-${this.getAlertIcon(type)} me-2"></i>
                <span>${message}</span>
                <button type="button" class="btn-close ms-auto" onclick="this.parentElement.parentElement.remove()"></button>
            </div>
        `;

        document.body.appendChild(alertDiv);

        // Auto-remove after duration (if specified)
        if (duration > 0) {
            setTimeout(() => {
                if (alertDiv.parentNode) {
                    alertDiv.remove();
                }
            }, duration);
        }
    },

    // Get icon for alert type
    getAlertIcon: function (type) {
        const icons = {
            'success': 'check-circle',
            'danger': 'exclamation-triangle',
            'warning': 'exclamation-triangle',
            'info': 'info-circle'
        };
        return icons[type] || 'info-circle';
    },

    // Format attendance percentage with color coding
    formatAttendancePercentage: function (percentage) {
        let className = 'attendance-good';
        if (percentage < 75) {
            className = percentage >= 60 ? 'attendance-warning' : 'attendance-danger';
        }
        return `<span class="${className}">${percentage.toFixed(1)}%</span>`;
    },

    // Validate QR code data format
    validateQRData: function (qrData) {
        if (!qrData || qrData.trim().length === 0) {
            return { valid: false, message: 'QR code data is required' };
        }

        // Basic validation - you can enhance this based on your QR code format
        if (qrData.length < 10) {
            return { valid: false, message: 'QR code data appears to be invalid' };
        }

        return { valid: true };
    },

    // Format date for display
    formatDate: function (dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'short',
            day: 'numeric',
            hour: '2-digit',
            minute: '2-digit'
        });
    },

    // Debounce function for search inputs
    debounce: function (func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },

    // Copy text to clipboard
    copyToClipboard: function (text) {
        if (navigator.clipboard) {
            navigator.clipboard.writeText(text).then(() => {
                this.showSuccess('Copied to clipboard!');
            }).catch(() => {
                this.fallbackCopyTextToClipboard(text);
            });
        } else {
            this.fallbackCopyTextToClipboard(text);
        }
    },

    // Fallback copy function
    fallbackCopyTextToClipboard: function (text) {
        const textArea = document.createElement('textarea');
        textArea.value = text;
        textArea.style.position = 'fixed';
        textArea.style.left = '-999999px';
        textArea.style.top = '-999999px';
        document.body.appendChild(textArea);
        textArea.focus();
        textArea.select();

        try {
            document.execCommand('copy');
            this.showSuccess('Copied to clipboard!');
        } catch (err) {
            this.showError('Failed to copy to clipboard');
        }

        document.body.removeChild(textArea);
    },

    // Initialize tooltips (if using Bootstrap tooltips)
    initTooltips: function () {
        const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
        tooltipTriggerList.map(function (tooltipTriggerEl) {
            return new bootstrap.Tooltip(tooltipTriggerEl);
        });
    },

    // Initialize the application
    init: function () {
        console.log('AttendMind application initialized');

        // Initialize tooltips if Bootstrap is available
        if (typeof bootstrap !== 'undefined') {
            this.initTooltips();
        }

        // Add smooth scrolling to anchor links
        document.querySelectorAll('a[href^="#"]').forEach(anchor => {
            anchor.addEventListener('click', function (e) {
                e.preventDefault();
                const target = document.querySelector(this.getAttribute('href'));
                if (target) {
                    target.scrollIntoView({
                        behavior: 'smooth'
                    });
                }
            });
        });

        // Add loading states to forms
        document.querySelectorAll('form').forEach(form => {
            form.addEventListener('submit', function () {
                const submitBtn = this.querySelector('button[type="submit"]');
                if (submitBtn) {
                    const originalText = submitBtn.innerHTML;
                    submitBtn.innerHTML = '<i class="fas fa-spinner fa-spin me-2"></i>Processing...';
                    submitBtn.disabled = true;

                    // Re-enable after 5 seconds as fallback
                    setTimeout(() => {
                        submitBtn.innerHTML = originalText;
                        submitBtn.disabled = false;
                    }, 5000);
                }
            });
        });
    }
};

// Student Portal specific functions
const StudentPortal = {
    currentStudentId: null,

    searchStudent: function (studentId) {
        this.currentStudentId = studentId;
        this.loadDashboard(studentId);
    },

    loadDashboard: function (studentId) {
        fetch(`${AttendMind.API_BASE}/student/${studentId}/dashboard`)
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    this.displayDashboard(data.data);
                } else {
                    AttendMind.showError(data.message);
                }
            })
            .catch(error => {
                AttendMind.showError('Failed to load dashboard: ' + error.message);
            });
    },

    displayDashboard: function (dashboard) {
        document.getElementById('studentName').textContent = dashboard.name;
        document.getElementById('rollNumber').textContent = dashboard.rollNumber;
        document.getElementById('totalClasses').textContent = dashboard.totalClasses;
        document.getElementById('presentClasses').textContent = dashboard.presentClasses;

        const percentageElement = document.getElementById('attendancePercentage');
        percentageElement.innerHTML = AttendMind.formatAttendancePercentage(dashboard.attendancePercentage);

        document.getElementById('safeLeaves').textContent = dashboard.safeLeaves;
        document.getElementById('studentDashboard').classList.remove('d-none');
    },

    generateQRCode: function (studentId) {
        const qrContainer = document.getElementById('qrCodeContainer');
        qrContainer.innerHTML = '<div class="spinner-border text-primary" role="status"></div>';

        fetch(`${AttendMind.API_BASE}/student/${studentId}/qr`)
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    this.displayQRCode(data.data);
                } else {
                    AttendMind.showError(data.message);
                    qrContainer.innerHTML = '<button id="generateQRBtn" class="btn btn-primary">Generate QR Code</button>';
                }
            })
            .catch(error => {
                AttendMind.showError('Failed to generate QR code: ' + error.message);
                qrContainer.innerHTML = '<button id="generateQRBtn" class="btn btn-primary">Generate QR Code</button>';
            });
    },

    displayQRCode: function (qrCodeBase64) {
        const qrContainer = document.getElementById('qrCodeContainer');
        qrContainer.innerHTML = `
            <img src="data:image/png;base64,${qrCodeBase64}" 
                 class="qr-code mb-3" 
                 alt="QR Code">
            <br>
            <button id="generateQRBtn" class="btn btn-primary btn-sm">
                <i class="fas fa-sync-alt me-2"></i>Regenerate
            </button>
        `;
    }
};

// Admin Portal specific functions
const AdminPortal = {
    markAttendance: function (qrData) {
        const validation = AttendMind.validateQRData(qrData);
        if (!validation.valid) {
            AttendMind.showError(validation.message);
            return;
        }

        fetch(`${AttendMind.API_BASE}/admin/attendance/scan`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ qrData: qrData })
        })
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    AttendMind.showSuccess(data.message || 'Attendance marked successfully!');
                    document.getElementById('qrData').value = '';
                } else {
                    AttendMind.showError(data.message);
                }
            })
            .catch(error => {
                AttendMind.showError('Failed to mark attendance: ' + error.message);
            });
    },

    loadAllStudents: function () {
        AttendMind.showLoading('studentsContainer');

        fetch(`${AttendMind.API_BASE}/admin/students`)
            .then(response => response.json())
            .then(data => {
                if (data.success) {
                    this.displayStudents(data.data);
                } else {
                    AttendMind.showError(data.message);
                    document.getElementById('studentsContainer').innerHTML =
                        '<p class="text-center text-muted">Failed to load students</p>';
                }
            })
            .catch(error => {
                AttendMind.showError('Failed to load students: ' + error.message);
                document.getElementById('studentsContainer').innerHTML =
                    '<p class="text-center text-muted">Failed to load students</p>';
            });
    },

    displayStudents: function (students) {
        const container = document.getElementById('studentsContainer');

        if (students.length === 0) {
            container.innerHTML = '<p class="text-center text-muted">No students found</p>';
            return;
        }

        const studentsHtml = students.map(student => `
            <div class="col-md-6 col-lg-4 mb-3">
                <div class="card student-card h-100">
                    <div class="card-body">
                        <h6 class="card-title">
                            <i class="fas fa-user me-2"></i>${student.name}
                        </h6>
                        <p class="card-text mb-1">
                            <strong>Roll:</strong> ${student.rollNumber}
                        </p>
                        <p class="card-text mb-1">
                            <strong>Department:</strong> ${student.department}
                        </p>
                        <p class="card-text mb-0">
                            <strong>Semester:</strong> ${student.semester}
                        </p>
                    </div>
                </div>
            </div>
        `).join('');

        container.innerHTML = `<div class="row">${studentsHtml}</div>`;
    }
};

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', function () {
    AttendMind.init();
});