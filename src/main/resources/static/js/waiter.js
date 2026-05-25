// waiter.js - Pure JavaScript, no Thymeleaf

// Global variables set from hidden inputs
function test(){
    console.log("test")
}
test()
var orderId = null;

function addItemRow() {
    var container = document.getElementById('orderItemsContainer');
    if (!container) return;
    var originalRow = document.querySelector('.item-row');
    if (!originalRow) return;
    var newRow = originalRow.cloneNode(true);
    // Clear values
    var selects = newRow.querySelectorAll('select');
    for (var i = 0; i < selects.length; i++) selects[i].selectedIndex = 0;
    var inputs = newRow.querySelectorAll('input');
    for (var i = 0; i < inputs.length; i++) {
        if (inputs[i].type === 'number') inputs[i].value = '1';
        else inputs[i].value = '';
    }
    container.appendChild(newRow);
}

function removeItemRow(btn) {
    var rows = document.querySelectorAll('.item-row');
    if (rows.length > 1) {
        btn.closest('.item-row').remove();
    } else {
        alert('You need at least one item');
    }
}

// Initialize dashboard
function initDashboard() {
    var addBtn = document.getElementById('addItemBtn');
    if (addBtn) addBtn.addEventListener('click', addItemRow);
    var container = document.getElementById('orderItemsContainer');
    if (container) {
        container.addEventListener('click', function(e) {
            if (e.target.classList.contains('remove-row-btn')) {
                removeItemRow(e.target);
            }
        });
    }
}

// Order details functions
function updateTotal() {
    var total = 0;
    var rows = document.querySelectorAll('#orderItemsBody tr');
    for (var i = 0; i < rows.length; i++) {
        var subtotalCell = rows[i].querySelector('.item-subtotal');
        if (subtotalCell) {
            total += parseFloat(subtotalCell.innerText.replace('$', ''));
        }
    }
    var totalSpan = document.getElementById('totalAmount');
    if (totalSpan) totalSpan.innerText = total.toFixed(2);
}

function updateSubtotal(row) {
    var qtyInput = row.querySelector('.item-qty');
    if (!qtyInput) return;
    var qty = parseInt(qtyInput.value);
    var priceCell = row.cells[2];
    var price = parseFloat(priceCell.innerText.replace('$', ''));
    var subtotal = qty * price;
    row.querySelector('.item-subtotal').innerHTML = '$' + subtotal.toFixed(2);
    updateTotal();
}

function addItemToOrder() {
    var productSelect = document.getElementById('newProductId');
    var productId = productSelect.value;
    var quantity = parseInt(document.getElementById('newQuantity').value);
    var productName = productSelect.options[productSelect.selectedIndex].text;
    var priceMatch = productName.match(/\$(\d+\.?\d*)/);
    var price = priceMatch ? parseFloat(priceMatch[1]) : 0;
    var cleanProductName = productName.split(' - $')[0];
    
    var tbody = document.getElementById('orderItemsBody');
    var newRow = tbody.insertRow();
    var tempId = 'temp_' + Date.now();
    newRow.id = 'itemRow_' + tempId;
    newRow.innerHTML = 
        '<td class="px-4 py-3">' + cleanProductName + '</td>' +
        '<td class="px-4 py-3"><input type="number" value="' + quantity + '" min="1" class="item-qty w-20 border rounded px-2 py-1" data-item-id="' + tempId + '" data-product-id="' + productId + '"></td>' +
        '<td class="px-4 py-3">$' + price.toFixed(2) + '</td>' +
        '<td class="px-4 py-3 item-subtotal">$' + (price * quantity).toFixed(2) + '</td>' +
        '<td class="px-4 py-3"><button type="button" class="remove-item-btn bg-red-500 text-white px-2 py-1 rounded text-sm hover:bg-red-600" data-id="' + tempId + '"><i class="fas fa-trash"></i> Remove</button></td>';
    
    document.getElementById('newQuantity').value = 1;
    updateTotal();
    
    var qtyInput = newRow.querySelector('.item-qty');
    qtyInput.addEventListener('change', function() { updateSubtotal(newRow); });
    var removeBtn = newRow.querySelector('.remove-item-btn');
    removeBtn.addEventListener('click', function() { removeItemRow2(tempId); });
}

function removeItemRow2(tempId) {
    var row = document.getElementById('itemRow_' + tempId);
    if (row) row.remove();
    updateTotal();
}

function saveChanges() {
    var status = document.getElementById('orderStatus').value;
    var customerName = document.getElementById('customerName').value;
    var specialInstructions = document.getElementById('specialInstructions').value;
    
    var updatedItems = [];
    var rows = document.querySelectorAll('#orderItemsBody tr');
    for (var i = 0; i < rows.length; i++) {
        var qtyInput = rows[i].querySelector('.item-qty');
        if (qtyInput) {
            var itemId = qtyInput.getAttribute('data-item-id');
            var productId = qtyInput.getAttribute('data-product-id');
            var quantity = parseInt(qtyInput.value);
            var isNew = itemId && itemId.toString().startsWith('temp_');
            updatedItems.push({ 
                id: isNew ? null : parseInt(itemId), 
                productId: parseInt(productId), 
                quantity: quantity
            });
        }
    }
    
    fetch('/waiter/orders/update/' + orderId, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            status: status,
            customerName: customerName,
            specialInstructions: specialInstructions,
            items: updatedItems
        })
    })
    .then(function(response) { return response.json(); })
    .then(function(data) {
        if (data.success) {
            alert('Order updated successfully!');
            location.reload();
        } else {
            alert('Error: ' + data.error);
        }
    })
    .catch(function(error) { alert('Error saving changes'); });
}

function downloadReceiptAsPDF() {
    fetch('/waiter/orders/receipt/' + orderId)
        .then(function(response) { return response.json(); })
        .then(function(data) {
            var itemsHtml = '';
            if (data.items && data.items.length > 0) {
                for (var i = 0; i < data.items.length; i++) {
                    var item = data.items[i];
                    itemsHtml += '<tr><td style="padding:8px">' + item.product.name + '</td><td style="padding:8px;text-align:center">' + item.quantity + '</td><td style="padding:8px;text-align:right">$' + item.product.price.toFixed(2) + '</td><td style="padding:8px;text-align:right">$' + (item.product.price * item.quantity).toFixed(2) + '</td></tr>';
                }
            }
            var receiptHtml = '<!DOCTYPE html><html><head><title>Receipt</title><style>body{font-family:monospace;padding:40px}.receipt{border:2px solid #333;padding:30px}.header{text-align:center;border-bottom:2px solid #333}.total{text-align:right;font-size:18px;font-weight:bold}</style></head><body><div class="receipt"><div class="header"><h1>RESTAURANT RECEIPT</h1><p>123 Main Street, City</p></div><p><strong>Order #:</strong> ' + data.order.id + '</p><p><strong>Date:</strong> ' + new Date(data.date).toLocaleString() + '</p><p><strong>Table:</strong> ' + (data.order.restaurantTable ? data.order.restaurantTable.tableNumber : 'N/A') + '</p><p><strong>Customer:</strong> ' + (data.order.customerName || 'Walk-in') + '</p><table width="100%" style="margin:20px 0">' + itemsHtml + '</table><div class="total">TOTAL: $' + data.order.totalAmount + '</div><div class="footer"><p>Thank you!</p></div></div></body></html>';
            var iframe = document.createElement('iframe');
            iframe.style.display = 'none';
            document.body.appendChild(iframe);
            var iframeDoc = iframe.contentWindow.document;
            iframeDoc.open();
            iframeDoc.write(receiptHtml);
            iframeDoc.close();
            setTimeout(function() {
                html2pdf().set({ filename: 'receipt_' + data.order.id + '.pdf' }).from(iframeDoc.body).save().then(function() { document.body.removeChild(iframe); });
            }, 500);
        })
        .catch(function(error) { alert('Error generating receipt'); });
}

function initOrderDetails() {
    var orderIdElem = document.getElementById('orderIdHolder');
    if (orderIdElem) orderId = parseInt(orderIdElem.value);
    var addBtn = document.getElementById('addItemToOrderBtn');
    if (addBtn) addBtn.addEventListener('click', addItemToOrder);
    var saveBtn = document.getElementById('saveChangesBtn');
    if (saveBtn) saveBtn.addEventListener('click', saveChanges);
    var downloadBtn = document.getElementById('downloadReceiptBtn');
    if (downloadBtn) downloadBtn.addEventListener('click', downloadReceiptAsPDF);
    var removeBtns = document.querySelectorAll('.remove-item-btn');
    for (var i = 0; i < removeBtns.length; i++) {
        var btn = removeBtns[i];
        var id = btn.getAttribute('data-id');
        if (id) btn.addEventListener('click', (function(iid) { return function() { removeItemRow2(iid); }; })(id));
    }
    var qtyInputs = document.querySelectorAll('.item-qty');
    for (var i = 0; i < qtyInputs.length; i++) {
        qtyInputs[i].addEventListener('change', function() { updateSubtotal(this.closest('tr')); });
    }
    updateTotal();
}

// Auto-run when DOM ready
document.addEventListener('DOMContentLoaded', function() {
    if (document.getElementById('orderItemsContainer')) {
        initDashboard();
    }
    if (document.getElementById('orderIdHolder')) {
        initOrderDetails();
    }
});