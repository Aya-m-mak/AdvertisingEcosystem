--
-- PostgreSQL database dump
--

\restrict FuUfHcHrC9dmdJq7onDRqlEdDpozVT5yLnULZrdKW09B1BSkXDgGePcaXmf5OT4

-- Dumped from database version 17.11
-- Dumped by pg_dump version 17.11

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Data for Name: products; Type: TABLE DATA; Schema: public; Owner: -
--

INSERT INTO public.products (id, name, category, description, price, image_url, stock, created_at) VALUES (2, '无线蓝牙耳机', '数码电子', '音质清晰，佩戴舒适，支持长时间续航。', 299.00, 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=900&q=80', 100, '2026-11-25 21:16:32.786363');
INSERT INTO public.products (id, name, category, description, price, image_url, stock, created_at) VALUES (3, '休闲运动鞋', '运动服饰', '时尚外观与舒适脚感结合，适合日常穿搭。', 399.00, 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=900&q=80', 80, '2026-11-25 21:16:32.786363');
INSERT INTO public.products (id, name, category, description, price, image_url, stock, created_at) VALUES (4, '家用咖啡机', '家居生活', '操作简单，快速出咖啡，享受香浓口感。', 899.00, 'https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?w=900&q=80', 30, '2026-11-25 21:16:32.786363');
INSERT INTO public.products (id, name, category, description, price, image_url, stock, created_at) VALUES (1, '轻薄笔记本电脑', '数码电子', '高性能处理器，轻薄便携设计，适合学习、办公与日常娱乐使用。', 4999.00, 'https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=900&q=80', 50, '2026-11-25 21:16:32.786363');


--
-- Name: products_id_seq; Type: SEQUENCE SET; Schema: public; Owner: -
--

SELECT pg_catalog.setval('public.products_id_seq', 4, true);


--
-- PostgreSQL database dump complete
--

\unrestrict FuUfHcHrC9dmdJq7onDRqlEdDpozVT5yLnULZrdKW09B1BSkXDgGePcaXmf5OT4

