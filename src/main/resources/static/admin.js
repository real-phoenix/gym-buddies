const token = localStorage.getItem('token');
const userRole = localStorage.getItem('role');

if (!token || userRole !== 'ADMIN') {
    window.location.href = 'login.html';
}

document.getElementById('userInfo').textContent = `Logged in as ${userRole}`;

// Load active members
async function loadActiveMembers() {
    try {
        const response = await fetch('/api/admin/active-memberships', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const members = await response.json();
        
        document.getElementById('totalMembers').textContent = `${members.length} Active`;
        document.getElementById('totalMembersCount').textContent = members.length;
        
        const tbody = document.getElementById('membersTableBody');
        tbody.innerHTML = members.map(m => `
            <tr class="hover:bg-gray-50">
                <td class="px-6 py-4 whitespace-nowrap font-medium text-gray-900">${m.userName}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600">${m.userEmail}</td>
                <td class="px-6 py-4 whitespace-nowrap font-mono text-sm">${m.membershipId}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                    <span class="px-3 py-1 bg-green-100 text-green-800 text-xs font-medium rounded-full">${m.planMonths}M</span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-600">${m.endDate}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                    <span class="px-3 py-1 bg-green-100 text-green-800 text-xs font-medium rounded-full">Active</span>
                </td>
            </tr>
        `).join('') || `
            <tr>
                <td colspan="6" class="px-6 py-8 text-center text-gray-500">No active members</td>
            </tr>
        `;
    } catch (error) {
        console.error('Error:', error);
        document.getElementById('membersTableBody').innerHTML = `
            <tr>
                <td colspan="6" class="px-6 py-8 text-center text-gray-500">Failed to load members</td>
            </tr>
        `;
    }
}

// Load membership analytics
async function loadMembershipStats() {
    try {
        const response = await fetch('/api/admin/membership-stats', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        const stats = await response.json();
        
        document.getElementById('totalMembersCount').textContent = stats.totalMembers || 0;
        
        const countsDiv = document.getElementById('membershipCounts');
        countsDiv.innerHTML = `
            <div>1 Month: ${stats['1'] || 0} members</div>
            <div>3 Months: ${stats['3'] || 0} members</div>
            <div>6 Months: ${stats['6'] || 0} members</div>
            <div>12 Months: ${stats['12'] || 0} members</div>
        `;
    } catch (error) {
        console.error('Error loading stats:', error);
        document.getElementById('totalMembersCount').textContent = 'Error';
        document.getElementById('membershipCounts').textContent = 'Failed to load';
    }
}

// Create membership form submit handler
document.getElementById('createMembershipForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const email = document.getElementById('memberEmail').value.trim();
    const planMonths = parseInt(document.querySelector('input[name="planMonths"]:checked').value);
    const startDate = document.getElementById('startDate').value;
    
    if (!email || !planMonths || !startDate) {
        alert('Please fill all fields');
        return;
    }
    
    try {
        const res = await fetch('/api/admin/memberships', {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ email, planMonths, startDate })
        });
        const text = await res.text();
        const createResult = document.getElementById('createResult');
        createResult.textContent = text;
        createResult.className = res.ok ? 
            'mt-4 p-3 bg-green-100 text-green-800 rounded' : 
            'mt-4 p-3 bg-red-100 text-red-800 rounded';
        createResult.classList.remove('hidden');
        
        if (res.ok) {
            loadActiveMembers();
            loadMembershipStats();
            document.getElementById('createMembershipForm').reset();
        }
    } catch (error) {
        alert('Failed to create membership');
    }
});

// Set default start date to today
document.getElementById('startDate').valueAsDate = new Date();

// Load data on page load
loadActiveMembers();
loadMembershipStats();
