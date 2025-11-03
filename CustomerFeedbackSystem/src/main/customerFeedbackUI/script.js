async function registerCustomer() {
  const name = document.getElementById('custName').value;
  const email = document.getElementById('custEmail').value;

  const response = await fetch('customer', {
    method: 'POST',
    headers: {'Content-Type': 'application/x-www-form-urlencoded'},
    body: `name=${encodeURIComponent(name)}&email=${encodeURIComponent(email)}`
  });

  const result = await response.json();
  alert(result.message);
}

async function submitFeedback() {
  const cid = document.getElementById('customerId').value;
  const pid = document.getElementById('productId').value;
  const text = document.getElementById('comment').value;

  const response = await fetch('feedback', {
    method: 'POST',
    headers: {'Content-Type': 'application/x-www-form-urlencoded'},
    body: `customerId=${cid}&productId=${pid}&feedbackText=${encodeURIComponent(text)}`
  });

  const result = await response.json();
  alert(result.reply || result.message);
}
